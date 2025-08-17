package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.common.enums.RuleType;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.EmployeeShiftError;
import com.unifocus.watson.server.hibernate.entity.RuleItem;
import com.unifocus.watson.server.hibernate.entity.RuleSet;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.labor.calcshift.rules.ScheduleChangeValidationRunner;
import com.unifocus.watson.server.labor.rules.RuleImplFactory;
import com.unifocus.watson.server.labor.rules.RuleUtils;
import com.unifocus.watson.server.labor.rules.algorithm.schedulerestriction.ScheduleRestrictionResult;
import com.unifocus.watson.server.labor.rules.algorithm.schedulerestriction.ScheduleRestrictionRuleImpl;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.timeclock.common.ScheduleChangeValidationResultDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@Scope("prototype")
public class ScheduleRestrictionRuleChecker extends AbstractCanWorkChecker {

   @Autowired
   private RuleUtils ruleUtils;
   @Autowired
   private RuleImplFactory ruleImplFactory;
   @Autowired
   private ScheduleChangeValidationRunner scheduleChangeValidationRunner;

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      RuleSet ruleSet = ruleUtils.getRuleSet(employeeShift.getEmployee(),
                                             employeeShift.getJob(),
                                             employeeShift.getShiftDate(),
                                             RuleType.SCHEDULE_RESTRICTION);

      if (ruleSet != null) {
         for (RuleItem ruleItem : ruleSet.getRuleItems()) {
            ScheduleRestrictionRuleImpl rule = ruleImplFactory.createRuleImpl(ruleItem.getRuleClass());
            ScheduleRestrictionResult result = rule.canEmployeeWorkShift(employeeData.getDataSet(), employeeShift, ruleItem);
            if (!result.isOK()) {

               setNotesForEmployee(scheduleModel, employeeData, result.getMessage());
               return false;
            }
         }
      }

      return true;
   }

   public Set<String> runStrictRestrictions(ScheduleCalcDataSet scheduleCalcDataSet, EmployeeShift employeeShift) {

      RuleSet ruleSet = ruleUtils.getRuleSet(employeeShift.getEmployee(),
                                             employeeShift.getJob(),
                                             employeeShift.getShiftDate(),
                                             RuleType.SCHEDULE_RESTRICTION);

      Set<String> strictMessages = new HashSet<String>();

      if (ruleSet != null) {
         for (RuleItem ruleItem : ruleSet.getRuleItems()) {
            ScheduleRestrictionRuleImpl rule = ruleImplFactory.createRuleImpl(ruleItem.getRuleClass());
            if (rule.isStrict(ruleItem)) {
               ScheduleRestrictionResult result = rule.canEmployeeWorkShift(scheduleCalcDataSet, employeeShift, ruleItem);
               if (!result.isOK()) {
                  strictMessages.add(result.getMessage());
               }
            }
         }
      }

      return strictMessages;
   }

   public ScheduleChangeValidationResultDTO runScheduleChangeValidationRules(ScheduleCalcDataSet scheduleCalcDataSet, EmployeeShift originalShift, EmployeeShift updatedShift, String penaltyChangeReasonDescription) {
      return scheduleChangeValidationRunner.runRules(scheduleCalcDataSet, originalShift, updatedShift, penaltyChangeReasonDescription);
   }

   public Set<EmployeeShiftError> runNonStrictRestrictions(ScheduleCalcDataSet scheduleCalcDataSet, EmployeeShift employeeShift) {

      RuleSet ruleSet = ruleUtils.getRuleSet(employeeShift.getEmployee(),
                                             employeeShift.getJob(),
                                             employeeShift.getShiftDate(),
                                             RuleType.SCHEDULE_RESTRICTION);

      Set<EmployeeShiftError> shiftErrors = new HashSet<EmployeeShiftError>();

      if (ruleSet != null) {
         for (RuleItem ruleItem : ruleSet.getRuleItems()) {
            ScheduleRestrictionRuleImpl rule = ruleImplFactory.createRuleImpl(ruleItem.getRuleClass());
            if (!rule.isStrict(ruleItem)) {
               ScheduleRestrictionResult result = rule.canEmployeeWorkShift(scheduleCalcDataSet, employeeShift, ruleItem);
               if (!result.isOK()) {
                  shiftErrors.add(new EmployeeShiftError(employeeShift, result.getShiftErrorType()));
               }
            }
         }
      }

      return shiftErrors;
   }
}
