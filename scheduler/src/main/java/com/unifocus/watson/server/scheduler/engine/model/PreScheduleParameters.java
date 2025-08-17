package com.unifocus.watson.server.scheduler.engine.model;

public class PreScheduleParameters {

   private final int orderNo;
   private final int groupNo;

   public PreScheduleParameters(int orderNo, int groupNo) {

      this.orderNo = orderNo;
      this.groupNo = groupNo;
   }

   public int getOrderNo() {

      return orderNo;
   }

   public int getGroupNo() {

      return groupNo;
   }
}
