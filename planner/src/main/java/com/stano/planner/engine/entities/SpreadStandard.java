package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class SpreadStandard {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private AssignmentShift assignmentShift;
   private KBI kbi;
   private Units dynamicSpreadUnitType;
   private SpreadStandardType spreadStandardType;
   private List<SpreadStandardRange> spreadStandardRanges = new ArrayList<>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public void setAssignment(Assignment assignment) {
      this.assignment = assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public void setStandardSet(StandardSet standardSet) {
      this.standardSet = standardSet;
   }

   public AssignmentShift getAssignmentShift() {
      return assignmentShift;
   }

   public void setAssignmentShift(AssignmentShift assignmentShift) {
      this.assignmentShift = assignmentShift;
   }

   public KBI getKbi() {
      return kbi;
   }

   public void setKbi(KBI kbi) {
      this.kbi = kbi;
   }

   public Units getDynamicSpreadUnitType() {
      return dynamicSpreadUnitType;
   }

   public void setDynamicSpreadUnitType(Units dynamicSpreadUnitType) {
      this.dynamicSpreadUnitType = dynamicSpreadUnitType;
   }

   public SpreadStandardType getSpreadStandardType() {
      return spreadStandardType;
   }

   public void setSpreadStandardType(SpreadStandardType spreadStandardType) {
      this.spreadStandardType = spreadStandardType;
   }

   public List<SpreadStandardRange> getSpreadStandardRanges() {
      return spreadStandardRanges;
   }

   public void setSpreadStandardRanges(List<SpreadStandardRange> spreadStandardRanges) {
      this.spreadStandardRanges = spreadStandardRanges;
   }
}
