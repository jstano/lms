package com.stano.planner.engine.entities;

import com.stano.planner.util.TIntPair;

import java.util.List;

public class AssignmentMinMaxCoverage {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private Environment environment;
   private List<TIntPair> staffValues;

   public int getId() {
      return id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public List<TIntPair> getStaffValues() {
      return staffValues;
   }
}
