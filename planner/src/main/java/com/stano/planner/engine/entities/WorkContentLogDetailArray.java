package com.stano.planner.engine.entities;

import com.stano.planner.util.TimeValuePair;

import java.util.ArrayList;
import java.util.List;

public class WorkContentLogDetailArray {
   private int id;
   private WorkContentLogDetail workContentLogDetail;
   private WorkContentLogDetailArrayType workContentLogDetailArrayType;
   private List<TimeValuePair> values = new ArrayList<TimeValuePair>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public WorkContentLogDetail getWorkContentLogDetail() {
      return workContentLogDetail;
   }

   public void setWorkContentLogDetail(WorkContentLogDetail workContentLogDetail) {
      this.workContentLogDetail = workContentLogDetail;
   }

   public WorkContentLogDetailArrayType getWorkContentLogDetailArrayType() {
      return workContentLogDetailArrayType;
   }

   public void setWorkContentLogDetailArrayType(WorkContentLogDetailArrayType workContentLogDetailArrayType) {
      this.workContentLogDetailArrayType = workContentLogDetailArrayType;
   }

   public List<TimeValuePair> getValues() {
      return values;
   }

   public void setValues(List<TimeValuePair> values) {
      this.values = values;
   }
}
