package com.stano.planner.engine.entities;

import com.stano.planner.util.TimeValuePair;

import java.util.ArrayList;
import java.util.List;

public class WorkContentLogArray {
   private int id;
   private WorkContentLog workContentLog;
   private WorkContentLogArrayType workContentLogArrayType;
   private List<TimeValuePair> values = new ArrayList<>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public WorkContentLog getWorkContentLog() {
      return workContentLog;
   }

   public void setWorkContentLog(WorkContentLog workContentLog) {
      this.workContentLog = workContentLog;
   }

   public WorkContentLogArrayType getWorkContentLogArrayType() {
      return workContentLogArrayType;
   }

   public void setWorkContentLogArrayType(WorkContentLogArrayType workContentLogArrayType) {
      this.workContentLogArrayType = workContentLogArrayType;
   }

   public List<TimeValuePair> getValues() {
      return values;
   }

   public void setValues(List<TimeValuePair> values) {
      this.values = values;
   }
}
