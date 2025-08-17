package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class AssignmentShift {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private String shiftName;
   private int shiftNo;
   private double wage;
   private List<AssignmentShiftDetail> shiftDetails = new ArrayList<AssignmentShiftDetail>();

   public int getId() {
      return id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public String getShiftName() {
      return shiftName;
   }

   public int getShiftNo() {
      return shiftNo;
   }

   public double getWage() {
      return wage;
   }

   public List<AssignmentShiftDetail> getShiftDetails() {
      return shiftDetails;
   }
}
