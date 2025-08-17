package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class CancelShiftRequestsService {

   public void cancelShiftRequests(ScheduleModel scheduleModel) {

      //TODO: need to implement this correctly
//      List<Integer> deletedEmployeeShiftIdList =
//         getSession().createCriteria(EmployeeShift.class)
//            .add(Restrictions.in("job.id", model.getJobIDs()))
//            .add(Restrictions.ge("shiftDate", model.getDatePeriod().getStartDate()))
//            .add(Restrictions.le("shiftDate", model.getDatePeriod().getEndDate()))
//            .add(Restrictions.ne("shiftType", ShiftType.ACTUAL))
//            .add(Restrictions.eq("shiftCategory", currentProperty.getProperty().getDefaultShiftCategory()))
//            .setProjection(Projections.distinct(Projections.property("id")))
//            .list();
//
//      List<Integer> deletedPlannedShiftIdList =
//         getSession().createCriteria(EmployeeShift.class)
//            .add(Restrictions.in("job.id", model.getJobIDs()))
//            .add(Restrictions.ge("shiftDate", model.getDatePeriod().getStartDate()))
//            .add(Restrictions.le("shiftDate", model.getDatePeriod().getEndDate()))
//            .add(Restrictions.eq("shiftType", ShiftType.GENERATED))
//            .setProjection(Projections.distinct(Projections.property("id")))
//            .list();
//
//      Map resultMap = new HashMap();
//      shiftRequestCanceller.cancelRequestsWithShiftIds(resultMap, deletedPlannedShiftIdList, deletedEmployeeShiftIdList);
//
//      Map<Integer, String> requestIdMessageMap = (Map<Integer, String>)resultMap.get("requestIdMessageMap");
//      if (requestIdMessageMap != null) {
//         WatsonServerContext.getBean(NotifyEmployeeShiftRequestCancelCommand.class, requestIdMessageMap).execute();
//      }
   }
}
