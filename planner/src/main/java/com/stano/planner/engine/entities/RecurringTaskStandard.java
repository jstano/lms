package com.stano.planner.engine.entities;

import com.stano.planner.util.DateUtil;
import com.unifocus.framework.datetime.DateTimeConstants;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecurringTaskStandard {
   private static final int LAST_DAY_OF_THE_MONTH = -1;

   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private KBI kbi;
   private String name;
   private LocalDate initialDate;
   private FrequencyType frequencyType;
   private int dailyInterval;
   private int weeklyInterval;
   private Set<DayOfWeek> weeklyDaysOfWeek = new HashSet<DayOfWeek>();
   private MonthlyIntervalType monthlyIntervalType;
   private int monthlyDayOfMonth;
   private int monthlyEveryNthWeek;
   private DayOfWeek monthlyDayOfWeek;
   private Set<Month> monthlySelectedMonths = new HashSet<Month>();
   private OccurrenceType occurrenceType;
   private AssignmentShift occursDuringShift;
   private LocalTime occursAtTime;
   private double occursEveryNHours;
   private LocalTime occursStartingAtTime;
   private LocalTime occursEndingAtTime;
   private DurationType durationType;
   private List<RecurringVariableWork> recurringVariableWorks = new ArrayList<RecurringVariableWork>();
   private double fixedHours;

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

   public KBI getKbi() {
      return kbi;
   }

   public void setKbi(KBI kbi) {
      this.kbi = kbi;
   }

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public LocalDate getInitialDate() {
      return initialDate;
   }

   public void setInitialDate(LocalDate initialDate) {
      this.initialDate = initialDate;
   }

   public FrequencyType getFrequencyType() {
      return frequencyType;
   }

   public void setFrequencyType(FrequencyType frequencyType) {
      this.frequencyType = frequencyType;
   }

   public int getDailyInterval() {
      return dailyInterval;
   }

   public void setDailyInterval(int dailyInterval) {
      this.dailyInterval = dailyInterval;
   }

   public int getWeeklyInterval() {
      return weeklyInterval;
   }

   public void setWeeklyInterval(int weeklyInterval) {
      this.weeklyInterval = weeklyInterval;
   }

   public Set<DayOfWeek> getWeeklyDaysOfWeek() {
      return weeklyDaysOfWeek;
   }

   public void setWeeklyDaysOfWeek(Set<DayOfWeek> weeklyDaysOfWeek) {
      this.weeklyDaysOfWeek = weeklyDaysOfWeek;
   }

   public MonthlyIntervalType getMonthlyIntervalType() {
      return monthlyIntervalType;
   }

   public void setMonthlyIntervalType(MonthlyIntervalType monthlyIntervalType) {
      this.monthlyIntervalType = monthlyIntervalType;
   }

   public int getMonthlyDayOfMonth() {
      return monthlyDayOfMonth;
   }

   public void setMonthlyDayOfMonth(int monthlyDayOfMonth) {
      this.monthlyDayOfMonth = monthlyDayOfMonth;
   }

   public int getMonthlyEveryNthWeek() {
      return monthlyEveryNthWeek;
   }

   public void setMonthlyEveryNthWeek(int monthlyEveryNthWeek) {
      this.monthlyEveryNthWeek = monthlyEveryNthWeek;
   }

   public DayOfWeek getMonthlyDayOfWeek() {
      return monthlyDayOfWeek;
   }

   public void setMonthlyDayOfWeek(DayOfWeek monthlyDayOfWeek) {
      this.monthlyDayOfWeek = monthlyDayOfWeek;
   }

   public Set<Month> getMonthlySelectedMonths() {
      return monthlySelectedMonths;
   }

   public void setMonthlySelectedMonths(Set<Month> monthlySelectedMonths) {
      this.monthlySelectedMonths = monthlySelectedMonths;
   }

   public OccurrenceType getOccurrenceType() {
      return occurrenceType;
   }

   public void setOccurrenceType(OccurrenceType occurrenceType) {
      this.occurrenceType = occurrenceType;
   }

   public AssignmentShift getOccursDuringShift() {
      return occursDuringShift;
   }

   public void setOccursDuringShift(AssignmentShift occursDuringShift) {
      this.occursDuringShift = occursDuringShift;
   }

   public LocalTime getOccursAtTime() {
      return occursAtTime;
   }

   public void setOccursAtTime(LocalTime occursAtTime) {
      this.occursAtTime = occursAtTime;
   }

   public double getOccursEveryNHours() {
      return occursEveryNHours;
   }

   public void setOccursEveryNHours(double occursEveryNHours) {
      this.occursEveryNHours = occursEveryNHours;
   }

   public LocalTime getOccursStartingAtTime() {
      return occursStartingAtTime;
   }

   public void setOccursStartingAtTime(LocalTime occursStartingAtTime) {
      this.occursStartingAtTime = occursStartingAtTime;
   }

   public LocalTime getOccursEndingAtTime() {
      return occursEndingAtTime;
   }

   public void setOccursEndingAtTime(LocalTime occursEndingAtTime) {
      this.occursEndingAtTime = occursEndingAtTime;
   }

   public DurationType getDurationType() {
      return durationType;
   }

   public void setDurationType(DurationType durationType) {
      this.durationType = durationType;
   }

   public List<RecurringVariableWork> getRecurringVariableWorks() {
      return recurringVariableWorks;
   }

   public void setRecurringVariableWorks(List<RecurringVariableWork> recurringVariableWorks) {
      this.recurringVariableWorks = recurringVariableWorks;
   }

   public double getFixedHours() {
      return fixedHours;
   }

   public void setFixedHours(double fixedHours) {
      this.fixedHours = fixedHours;
   }

   public boolean isApplicableToDate(LocalDate date) {
      if (date.isBefore(initialDate)) {
         return false;
      }

      switch (frequencyType) {
         case DAILY:
            return checkDailyFrequency(date);
         case WEEKLY:
            return checkWeeklyFrequency(date);
         case MONTHLY:
            return checkMonthlyFrequency(date);
         default:
            return false;
      }
   }

   private boolean checkDailyFrequency(LocalDate date) {
      if (dailyInterval == 1) {
         return true;
      }

      int interval = DateUtil.daysBetween(initialDate, date);
      return interval % dailyInterval == 0;
   }

   private boolean checkWeeklyFrequency(LocalDate date) {
      if (!weeklyDaysOfWeek.contains(date.getDayOfWeek())) {
         return false;
      }

      if (weeklyInterval == 1) {
         return true;
      }

      return checkForTwoWeekIntervals(date);
   }

   private boolean checkForTwoWeekIntervals(LocalDate date) {
      Map<DayOfWeek, LocalDate> initialDates = buildMapOfInitialDatesForTheFirstWeek();
      int interval = DateUtil.daysBetween(initialDates.get(date.getDayOfWeek()), date);
      int numberOfDaysInTwoWeeks = DateTimeConstants.DAYS_PER_WEEK * 2;

      return interval % numberOfDaysInTwoWeeks == 0;
   }

   private boolean checkMonthlyFrequency(LocalDate date) {
      if (!monthlySelectedMonths.contains(Month.of(date.getMonthValue()))) {
         return false;
      }

      if (monthlyIntervalType == MonthlyIntervalType.DAY_N_OF_EVERY_MONTH) {
         return checkForDayNOfEveryMonth(date, monthlyDayOfMonth);
      }

      return checkTheNthWeek(date, monthlyEveryNthWeek);
   }

   private boolean checkForDayNOfEveryMonth(LocalDate date, int monthlyDayOfMonth) {
      if (monthlyDayOfMonth == LAST_DAY_OF_THE_MONTH) {
         return date.equals(date.with(TemporalAdjusters.lastDayOfMonth()));
      }

      return date.getDayOfMonth() == monthlyDayOfMonth;
   }

   private boolean checkTheNthWeek(LocalDate date, int monthlyEveryNthWeek) {
      LocalDate firstDateOfDOW = getFirstDayOfTheWeek(date);

      return date.equals(firstDateOfDOW.plusDays((monthlyEveryNthWeek - 1) * DateTimeConstants.DAYS_PER_WEEK));
   }

   private LocalDate getFirstDayOfTheWeek(LocalDate date) {
      LocalDate firstDateOfDOW = date.withDayOfMonth(1);
      while (firstDateOfDOW.getDayOfWeek() != monthlyDayOfWeek) {//.getISODayNo()
         firstDateOfDOW = firstDateOfDOW.plusDays(1);
      }

      return firstDateOfDOW;
   }

   private Map<DayOfWeek, LocalDate> buildMapOfInitialDatesForTheFirstWeek(){
      Property property = assignment.getProperty();
      DayOfWeek weekEndingDay = DayOfWeek.of(property.getWeekEndDay());//TODO:need to translate to ISO
      DayOfWeek initialDateDayOfWeek = initialDate.getDayOfWeek();
      Map<DayOfWeek, LocalDate> initialDates = new HashMap<DayOfWeek, LocalDate>();

      DayOfWeek[] orderedWeek = new DayOfWeek[7];
      orderedWeek[6] = weekEndingDay;
      int indexOfInitialDayOfWeek = 6;

      for(int i=5; i >= 0; i--){
         orderedWeek[i] = orderedWeek[i+1].minus(1);//getPriorDayOfWeek()
         if(orderedWeek[i] == initialDateDayOfWeek){
            indexOfInitialDayOfWeek = i;
         }
      }

      for(int i=0; i<=6; i++){
         initialDates.put(orderedWeek[i],initialDate.plusDays(i-indexOfInitialDayOfWeek));
      }

      return initialDates;
   }

   public RecurringTaskStandardCalculationResult getFixedHoursWithFormula() {

      RecurringTaskStandardCalculationResult result = new RecurringTaskStandardCalculationResult();
      result.setTotalWorkHours(fixedHours);
      result.setFormulaDescription(String.format("Fixed Work: %.2f", fixedHours));

      return result;
   }

   public RecurringTaskStandardCalculationResult getTotalVariableHoursWithFormula(int kbiValue) {

      double variableHours = 0;
      RecurringVariableWork recurringVariableWorkUsed = null;

      for (RecurringVariableWork recurringVariableWork : recurringVariableWorks) {
         if (kbiValue >= recurringVariableWork.getFromVolume() && kbiValue <= recurringVariableWork.getToVolume()) {
            recurringVariableWorkUsed = recurringVariableWork;
            variableHours = calculateWork(recurringVariableWork, kbiValue);
         }
      }
      RecurringTaskStandardCalculationResult result = new RecurringTaskStandardCalculationResult();
      result.setTotalWorkHours(variableHours);
      result.setFormulaDescription(formatFormula(kbiValue, recurringVariableWorkUsed, variableHours));
      result.setRecurringVariableWorkUsed(recurringVariableWorkUsed);

      return result;
   }

   private double calculateWork(RecurringVariableWork recurringVariableWork, int kbiValue) {
      double additionalWork = 0;
      if (kbiValue > 0 && recurringVariableWork.getPerNumberUnits() > 0) {
         int multiplier = kbiValue / recurringVariableWork.getPerNumberUnits();
         additionalWork = recurringVariableWork.getAdditionalHours() * multiplier;
      }
      return recurringVariableWork.getBaseHours() + additionalWork;
   }

   private String formatFormula(int kbiValue, RecurringVariableWork recurringVariableWork, double variableHours) {

      if (recurringVariableWork == null) {
         return String.format("Variable Work: KBI Value - %d, Volume Range : No Range Matched.  Calculated Hours: 0.00", kbiValue);
      }

      String toValueStr = recurringVariableWork.getToVolume() == Integer.MAX_VALUE ? "Max" : Integer.toString(recurringVariableWork.getToVolume());

      return String.format("Variable Work: KBI Value - %d, Volume Range - %d to %s, Base Hours - %.2f, Additional Hours - %.2f per %d units.  Calculated Hours: %.2f",
                           kbiValue, recurringVariableWork.getFromVolume(), toValueStr, recurringVariableWork.getBaseHours(),
                           recurringVariableWork.getAdditionalHours(), recurringVariableWork.getPerNumberUnits(), variableHours);
   }
}
