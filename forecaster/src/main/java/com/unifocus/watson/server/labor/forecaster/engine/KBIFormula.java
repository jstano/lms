package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.Connection;
import com.unifocus.watson.shared.IWatsonData;
import com.unifocus.watson.shared.data.Property;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Stack;

public class KBIFormula {

   public KBIFormula(KBI kbi, KBIReaderWriter kbiReaderWriter, KBIList kbiList, String formulaText) {

      this.kbi = kbi;
      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiList = kbiList;
      this.formulaText = formulaText;
   }

   public KBIFormula(KBIFormula formula, String formulaText) {

      this.kbi = formula.kbi;
      this.kbiReaderWriter = formula.kbiReaderWriter;
      this.kbiList = formula.kbiList;
      this.formulaText = formulaText;
   }

   public Double calculate(TDate date, KBIStatType valueType) throws KBIComputeException, DataAccessException, InvalidDateException {

      return calculateFast(date, valueType);
   }

   public Double calculateFast(TDate date, KBIStatType valueType) throws KBIComputeException, DataAccessException, InvalidDateException {
      // create the parse list if it has not been created yet
      if (parseList == null) {
         parse();
      }

      // check for recursive errors
      if (computing) {
         throw new KBIComputeException(kbi.getCode(), "Recursive Error");
      }

      // if the formula is blank
      if (parseList.size() == 0) {
         return new Double(0.0);
      }

      // set the computing flag to true so that recursive errors can be located
      computing = true;

      // create the stacks
      Stack operands = new Stack();
      Stack operations = new Stack();

      // create a formula reader object with the formula text
      Iterator iterator = parseList.iterator();

      // parse the formula
      while (iterator.hasNext()) {
         Object item = iterator.next();

         if (item instanceof KBICode) {
            KBICode kbiCode = (KBICode)item;

            operands.push(kbiCode.calculate(date, kbiReaderWriter, valueType));
         }
         else if (item instanceof Function) {
            Function function = (Function)item;

            Double value = function.calculate(date, valueType);

            if (value == null) {
               value = new Double(0.0);
            }

            operands.push(value);
         }
         else if (item instanceof Double) {
            operands.push(item);
         }
         else if (item instanceof KBIFormula) {
            KBIFormula subFormula = (KBIFormula)item;

            Double value = subFormula.calculate(date, valueType);

            if (value == null) {
               value = new Double(0.0);
            }

            operands.push(value);
         }
         else if (item instanceof Operation) {
            Operation newOperation = (Operation)item;

            while (!operations.empty()) {
               Operation operation = (Operation)operations.peek();

               if (newOperation.getPriority() <= operation.getPriority()) {
                  operation = (Operation)operations.pop();

                  Double value2 = (Double)operands.pop();
                  Double value1 = (Double)operands.pop();

                  operands.push(operation.calculate(value1, value2));
               }
               else {
                  break;
               }
            }

            operations.push(newOperation);
         }
      }

      // perform any remaining computations
      while (!operations.empty()) {
         Operation operation = (Operation)operations.pop();

         Double value2 = null;
         Double value1 = null;

         if (!operands.empty()) {
            value2 = (Double)operands.pop();
         }

         if (!operands.empty()) {
            value1 = (Double)operands.pop();
         }

         if (value1 != null && value2 != null) {
            operands.push(operation.calculate(value1, value2));
         }
         else if (value2 != null && value1 == null && operation instanceof SubtractOperation) {
            operands.push(operation.calculate(new Double(0.0), value2));
         }
      }

      // pop the result off of the stack
      Double result = null;

      if (!operands.empty()) {
         result = (Double)operands.pop();
      }
      else {
         result = new Double(0.0);
      }

      // set the computing flag to false
      computing = false;

      // return the result
      return new Double(result);
   }

   /**
    * Get the attached KBIReaderWriter object.
    */
   public KBIReaderWriter getKBIReaderWriter() {

      return kbiReaderWriter;
   }

   /**
    * Get the attached KBIList object.
    */
   public KBIList getKBIList() {

      return kbiList;
   }

   /**
    * Get the associated watsonData object.
    */
   public IWatsonData getWatsonData() {

      return kbiReaderWriter.getWatsonData();
   }

   /**
    * Get the associated connection object.
    */
   public Connection getConnection() {

      return kbiReaderWriter.getConnection();
   }

   /**
    * Get the associated property object.
    */
   public Property getProperty() throws DataAccessException {

      return kbiReaderWriter.getProperty();
   }

   private Double getKBIValue(FormulaReader formulaReader, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBICode kbi = new KBICode(formulaReader, this);

      return kbi.calculate(date, kbiReaderWriter, valueType);
   }

   private Double getFunctionValue(FormulaReader formulaReader, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double result = null;

      Function function = Function.createFunction(this, formulaReader);

      result = function.calculate(date, valueType);

      if (result == null) {
         result = new Double(0.0);
      }

      return result;
   }

   private KBIFormula getSubFormula(FormulaReader formulaReader) throws DataAccessException, KBIComputeException {

      boolean foundClosingParenthesis = false;

      int numberParens = 1;

      // extract the formula text, stuff between the parenthesis
      StringBuffer temp = new StringBuffer();

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '(') {
            numberParens++;
         }
         else if (ch == ')') {
            numberParens--;

            if (numberParens == 0) {
               foundClosingParenthesis = true;

               break;
            }
         }

         temp.append(ch);
      }

      if (!foundClosingParenthesis) {
         throw new KBIComputeException(kbi.getCode(), "Unable to locate the closing parenthesis.");
      }

      // calculate the formula using a new KBIFormula object
      KBIFormula result = null;

      String subFormulaText = temp.toString();

      if (subFormulaText.length() > 0) {
         result = new KBIFormula(this, subFormulaText);
      }

      return result;
   }

   private Double getSubFormulaValue(FormulaReader formulaReader, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {
      // calculate the formula text using a new KBIFormula object
      Double result = null;

      KBIFormula subFormula = getSubFormula(formulaReader);

      if (subFormula != null) {
         result = subFormula.calculate(date, valueType);
      }

      if (result == null) {
         result = new Double(0.0);
      }

      return result;
   }

   private Double getConstantValue(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (!Character.isDigit(ch) && ch != '.') {
            formulaReader.reset();
            break;
         }

         formulaReader.mark();

         temp.append(ch);
      }

      return new Double(temp.toString());
   }

   private void parse() throws KBIComputeException, DataAccessException {

      parseList = new ArrayList();

      // if the formula is blank
      if (formulaText == null || formulaText.trim().length() == 0) {
         return;
      }

      // create a formula reader object with the formula text
      FormulaReader formulaReader = new FormulaReader(formulaText);

      // parse the formula
      while (formulaReader.hasNext()) {
         formulaReader.mark();

         char ch = formulaReader.next();

         if (ch == '#') {
            parseList.add(new KBICode(formulaReader, this));
         }
         else if (ch == '@') {
            parseList.add(Function.createFunction(this, formulaReader));
         }
         else if (ch == '(') {
            parseList.add(getSubFormula(formulaReader));
         }
         else if (Character.isDigit(ch) || ch == '.') {
            formulaReader.reset();

            parseList.add(getConstantValue(formulaReader));
         }
         else if (Operation.isOperation(ch)) {
            parseList.add(Operation.newOperation(ch));
         }
      }
   }

   protected KBI kbi;
   protected KBIReaderWriter kbiReaderWriter;
   protected KBIList kbiList;
   protected String formulaText;
   protected boolean computing;
   protected List parseList;
}
