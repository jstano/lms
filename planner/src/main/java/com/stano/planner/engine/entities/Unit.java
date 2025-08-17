package com.stano.planner.engine.entities;

public class Unit {
   private int id;
   private Property property;
   private String pluralName;
   private String singularName;
   private String symbol;
   private String comment;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getPluralName() {
      return pluralName;
   }

   public String getSingularName() {
      return singularName;
   }

   public String getSymbol() {
      return symbol;
   }

   public String getComment() {
      return comment;
   }
}
