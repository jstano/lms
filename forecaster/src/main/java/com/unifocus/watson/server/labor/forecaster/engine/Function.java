package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.Connection;
import com.unifocus.watson.shared.data.Property;

/**
 * This is the base class for all function classes.
 */
public abstract class Function {

   public static Function createFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      Function result = null;

      String functionName = getFunctionName(formula.kbi.getCode(), formulaReader);

      if (functionName.equalsIgnoreCase("ARRIVALSTTL")) {
         result = new ArrivalsTotalFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("AVG")) {
         result = new AverageFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("CFGROOMS")) {
         result = new ConfigRoomsFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("DEPARTSTTL")) {
         result = new DeparturesTotalFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("GUESTSTTL")) {
         result = new GuestsTotalFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("MAX")) {
         result = new MaxFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("MIN")) {
         result = new MinFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("PAVG")) {
         result = new PastAverageFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("REVTTL")) {
         result = new RevenueTotalFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("ROOMSTTL")) {
         result = new RoomsTotalFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("SUM")) {
         result = new SumFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("READKBI") || functionName.equalsIgnoreCase("READLABORKBI")) {
         result = new ReadLaborKBIFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("READBUDGETKBI")) {
         result = new ReadBudgetKBIFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("DAYSINPERIOD")) {
         result = new DaysInPeriodFunction(formula, formulaReader);
      }
      else if (functionName.equalsIgnoreCase("SDLM")) {
         result = new SameDayLastMonthFunction(formula, formulaReader);
      }
      else {
         throw new KBIComputeException(formula.kbi.getCode(), "Invalid function name");
      }

      return result;
   }

   public abstract Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException;

   protected Function(KBIFormula formula) {

      this.formula = formula;
   }

   protected Double calculateExpression(String formulaText, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIFormula subFormula = new KBIFormula(formula, formulaText);

      Double result = subFormula.calculate(date, valueType);

      if (result == null) {
         result = new Double(0.0);
      }

      return result;
   }

   protected String parseSubFunction(FormulaReader formulaReader) throws KBIComputeException {

      StringBuilder temp = new StringBuilder("@");

      boolean parsedOK = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ')') {
            temp.append(ch);
            parsedOK = true;
            break;
         }

         temp.append(ch);
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing parenthesis for the function parameters.");
      }

      return temp.toString();
   }

   protected KBIReaderWriter getKBIReaderWriter() {

      return formula.getKBIReaderWriter();
   }

   protected KBIList getKBIList() {

      return formula.getKBIList();
   }

   protected Connection getConnection() {

      return formula.getConnection();
   }

   protected Property getProperty() throws DataAccessException {

      return formula.getProperty();
   }

   protected KBIFormula formula;

   private static String getFunctionName(String kbiCode, FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '(') {
            break;
         }

         temp.append(ch);
      }

      if (formulaReader.isAfterEnd()) {
         throw new KBIComputeException(kbiCode, "Unable to find the opening paranthesis for the function parameters.");
      }

      return temp.toString();
   }
}
