package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.*;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeShiftCloner {

   public EmployeeShift cloneEmployeeShiftAsGenerated(EmployeeShift employeeShiftToClone) {

      EmployeeShift newEmployeeShift = new EmployeeShift();

      copyEmployeeShiftData(employeeShiftToClone, newEmployeeShift);

      cloneAdjustments(employeeShiftToClone, newEmployeeShift);

      cloneErrors(employeeShiftToClone, newEmployeeShift);

      clonePunches(employeeShiftToClone, newEmployeeShift);

      return newEmployeeShift;
   }

   private void copyEmployeeShiftData(EmployeeShift employeeShiftToClone, EmployeeShift newEmployeeShift) {

      newEmployeeShift.setEmployee(employeeShiftToClone.getEmployee());
      newEmployeeShift.setJob(employeeShiftToClone.getJob());
      newEmployeeShift.setShiftDate(employeeShiftToClone.getShiftDate());
      newEmployeeShift.setShiftType(employeeShiftToClone.getShiftType());
      newEmployeeShift.setShiftCategory(employeeShiftToClone.getShiftCategory());
      newEmployeeShift.setSource(employeeShiftToClone.getSource());
      newEmployeeShift.setCreatedOnDT(employeeShiftToClone.getCreatedOnDT());
      newEmployeeShift.setAssignment(employeeShiftToClone.getAssignment());
      newEmployeeShift.setWorkedHours(employeeShiftToClone.getWorkedHours());
      newEmployeeShift.setNetHours(employeeShiftToClone.getNetHours());
      newEmployeeShift.setNetDollars(employeeShiftToClone.getNetDollars());
      newEmployeeShift.setRegHours(employeeShiftToClone.getRegHours());
      newEmployeeShift.setRegRate(employeeShiftToClone.getRegRate());
      newEmployeeShift.setRegDollars(employeeShiftToClone.getRegDollars());
      newEmployeeShift.setAutoOTHours(employeeShiftToClone.getAutoOTHours());
      newEmployeeShift.setOTHours(employeeShiftToClone.getOTHours());
      newEmployeeShift.setOtRate(employeeShiftToClone.getOtRate());
      newEmployeeShift.setOTDollars(employeeShiftToClone.getOTDollars());
      newEmployeeShift.setAutoDTHours(employeeShiftToClone.getAutoDTHours());
      newEmployeeShift.setDTHours(employeeShiftToClone.getDTHours());
      newEmployeeShift.setDtRate(employeeShiftToClone.getDtRate());
      newEmployeeShift.setDTDollars(employeeShiftToClone.getDTDollars());
      newEmployeeShift.setStartDateTime(employeeShiftToClone.getStartDateTime());
      newEmployeeShift.setEndDateTime(employeeShiftToClone.getEndDateTime());
      newEmployeeShift.setEmpApprovedDT(employeeShiftToClone.getEmpApprovedDT());
      newEmployeeShift.setMgrApprovedDT(employeeShiftToClone.getMgrApprovedDT());
      newEmployeeShift.setMgrApprovedBy(employeeShiftToClone.getMgrApprovedBy());
      newEmployeeShift.setCheckID(employeeShiftToClone.getCheckID());
      newEmployeeShift.setNotes(employeeShiftToClone.getNotes());
      newEmployeeShift.setFlags(employeeShiftToClone.getFlags());

      if (employeeShiftToClone.getPlannedShift() != null) {
         newEmployeeShift.setPlannedShift(clonePlannedShiftAsGenerated(employeeShiftToClone.getPlannedShift()));
      }
      else {
         newEmployeeShift.setPlannedShift(null);
      }
   }

   private void cloneAdjustments(EmployeeShift employeeShiftToClone, EmployeeShift newEmployeeShift) {

      for (EmployeeShiftAdjustment copyAdjustment : employeeShiftToClone.getAdjustments()) {
         EmployeeShiftAdjustment newAdjustment = new EmployeeShiftAdjustment();

         newAdjustment.setEmployeeShift(newEmployeeShift);
         newAdjustment.setSource(copyAdjustment.getSource());
         newAdjustment.setAdjType(copyAdjustment.getAdjType());
         newAdjustment.setReason(copyAdjustment.getReason());
         newAdjustment.setChangedOnDT(copyAdjustment.getChangedOnDT());
         newAdjustment.setChangedByUser(copyAdjustment.getChangedByUser());
         newAdjustment.setAdjHours(copyAdjustment.getAdjHours());
         newAdjustment.setRuleItem(copyAdjustment.getRuleItem());

         newEmployeeShift.addAdjustment(newAdjustment);
      }
   }

   private void cloneErrors(EmployeeShift employeeShiftToClone, EmployeeShift newEmployeeShift) {

      for (EmployeeShiftError copyError : employeeShiftToClone.getErrors()) {
         EmployeeShiftError newError = new EmployeeShiftError();

         newError.setEmployeeShift(newEmployeeShift);
         newError.setErrorType(copyError.getErrorType());

         newEmployeeShift.addError(newError);
      }
   }

   private void clonePunches(EmployeeShift employeeShiftToClone, EmployeeShift newEmployeeShift) {

      for (EmployeeShiftPunch copyPunch : employeeShiftToClone.getPunches()) {
         EmployeeShiftPunch newPunch = new EmployeeShiftPunch();

         newPunch.setEmployeeShift(newEmployeeShift);
         newPunch.setPunchType(copyPunch.getPunchType());
         newPunch.setRawPunch(copyPunch.getRawPunch());
         newPunch.setPunchTime(copyPunch.getPunchTime());
         newPunch.setAdjTime(copyPunch.getAdjTime());
         newPunch.setRoundedTime(copyPunch.getRoundedTime());
         newPunch.setBadgeNo(copyPunch.getBadgeNo());
         newPunch.setSource(copyPunch.getSource());
         newPunch.setRounded(copyPunch.getRounded());
         newPunch.setTimeClock(copyPunch.getTimeClock());
         newPunch.setLocation(copyPunch.getLocation());

         newEmployeeShift.addPunch(newPunch);
      }
   }

   private PlannedShift clonePlannedShiftAsGenerated(PlannedShift plannedShiftToClone) {

      PlannedShift newPlannedShift = new PlannedShift();

      newPlannedShift.setJob(plannedShiftToClone.getJob());
      newPlannedShift.setShiftType(plannedShiftToClone.getShiftType());
      newPlannedShift.setShiftDate(plannedShiftToClone.getShiftDate());
      newPlannedShift.setDateShiftGeneratedFrom(plannedShiftToClone.getDateShiftGeneratedFrom());
      newPlannedShift.setStartDateTime(plannedShiftToClone.getStartDateTime());
      newPlannedShift.setEndDateTime(plannedShiftToClone.getEndDateTime());
      newPlannedShift.setDuration(plannedShiftToClone.getDuration());
      newPlannedShift.setSource(plannedShiftToClone.getSource());
      newPlannedShift.setAssignment(plannedShiftToClone.getAssignment());
      newPlannedShift.setShiftCategory(plannedShiftToClone.getShiftCategory());

      return newPlannedShift;
   }
}
