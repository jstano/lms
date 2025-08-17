package com.stano.planner.engine.entities;

import com.unifocus.framework.datetime.DateTimeConstants;

public interface PlannerArraySizeConstants {
   static final int MINUTES_30 = 30;
   static final int MINUTES_15 = 15;
   static final int MINUTES_10 = 10;
   static final int MINUTES_5 = 5;

   static final int TWODAYS = 2;
   static final int THREEDAYS = 3;
   static final int ONEDAYSOF5 = DateTimeConstants.MINUTES_PER_DAY / MINUTES_5;
   static final int TWODAYSOF5 = ONEDAYSOF5 * TWODAYS;
   static final int THREEDAYSOF5 = ONEDAYSOF5 * THREEDAYS;

   static final int ONEDAYSOF10 = DateTimeConstants.MINUTES_PER_DAY / MINUTES_10;
   static final int TWODAYSOF10 = ONEDAYSOF10 * TWODAYS;
   static final int THREEDAYSOF10 = ONEDAYSOF10 * THREEDAYS;

   static final int ONEDAYSOF15 = DateTimeConstants.MINUTES_PER_DAY / MINUTES_15;
   static final int TWODAYSOF15 = ONEDAYSOF15 * TWODAYS;
   static final int THREEDAYSOF15 = ONEDAYSOF15 * THREEDAYS;

   static final int ONEDAYSOF30 = DateTimeConstants.MINUTES_PER_DAY / MINUTES_30;
   static final int TWODAYSOF30 = ONEDAYSOF30 * TWODAYS;
   static final int THREEDAYSOF30 = ONEDAYSOF30 * THREEDAYS;
}
