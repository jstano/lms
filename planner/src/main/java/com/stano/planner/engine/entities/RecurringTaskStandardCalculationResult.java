package com.stano.planner.engine.entities;

public class RecurringTaskStandardCalculationResult {
   private double totalWorkHours;
   private String formulaDescription;
   private RecurringVariableWork recurringVariableWorkUsed;

   public double getTotalWorkHours() {
      return totalWorkHours;
   }

   public void setTotalWorkHours(double totalWorkHours) {
      this.totalWorkHours = totalWorkHours;
   }

   public String getFormulaDescription() {
      return formulaDescription;
   }

   public void setFormulaDescription(String formulaDescription) {
      this.formulaDescription = formulaDescription;
   }
   public RecurringVariableWork getRecurringVariableWorkUsed() {
      return recurringVariableWorkUsed;
   }

   public void setRecurringVariableWorkUsed(RecurringVariableWork recurringVariableWorkUsed) {
      this.recurringVariableWorkUsed = recurringVariableWorkUsed;
   }
}
