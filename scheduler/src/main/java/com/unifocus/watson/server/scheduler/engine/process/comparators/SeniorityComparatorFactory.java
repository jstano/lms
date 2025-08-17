package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.common.enums.JCSortOrderType;

import java.util.HashMap;
import java.util.Map;

public final class SeniorityComparatorFactory {

   private static Map<JCSortOrderType, SeniorityComparator> seniorityComparatorMap = createSeniorityComparatorMap();

   public static SeniorityComparator getComparator(JCSortOrderType type) {

      return seniorityComparatorMap.get(type);
   }

   private static Map<JCSortOrderType, SeniorityComparator> createSeniorityComparatorMap() {

      Map<JCSortOrderType, SeniorityComparator> seniorityComparatorMap = new HashMap<JCSortOrderType, SeniorityComparator>();

      seniorityComparatorMap.put(JCSortOrderType.ASSIGNMENT_ORDER, new AssignmentOrderComparator());
      seniorityComparatorMap.put(JCSortOrderType.ASSIGNMENT_RANK, new AssignmentRankComparator());
      seniorityComparatorMap.put(JCSortOrderType.DEFAULT, new DefaultSeniorityComparator());
      seniorityComparatorMap.put(JCSortOrderType.EMPLOYEE_TYPE, new EmployeeTypeComparator());
      seniorityComparatorMap.put(JCSortOrderType.FULLTIME, new FullTimeComparator());
      seniorityComparatorMap.put(JCSortOrderType.HIRE_DATE, new HireDateComparator());
      seniorityComparatorMap.put(JCSortOrderType.SKILL_DATE, new JobSeniorityDateComparator());
      seniorityComparatorMap.put(JCSortOrderType.SKILL_RANK, new JobRankComparator());

      return seniorityComparatorMap;
   }

   private SeniorityComparatorFactory() {

   }
}
