package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.hibernate.SQLRestrictions;
import com.unifocus.watson.common.enums.PlanType;
import com.unifocus.watson.server.dao.PlannedShiftDAO;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import org.hibernate.criterion.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@Scope("prototype")
public class ForecastPlannedShiftLoader {

   @Autowired
   private PlannedShiftDAO plannedShiftDAO;

   @SuppressWarnings("unchecked")
   public List<PlannedShift> loadForecastPlannedShiftsForJobsAndDates(int propertyId, Collection<Integer> jobIDs, DateRange dateRange) {

      if (jobIDs.isEmpty()) {
         return new ArrayList<PlannedShift>();
      }

      return plannedShiftDAO.createCriteria()
                            .add(SQLRestrictions.betweenDates("shiftDate", dateRange.getStartDate(), dateRange.getEndDate()))
                            .add(SQLRestrictions.eqString("shiftType", PlanType.FORECAST.getCode()))
                            .add(SQLRestrictions.in("jobId", jobIDs))
                            .add(SQLRestrictions.eqNumber("propertyId", propertyId))
                            .addOrder(Order.asc("startDateTime"))
                            .list();
   }
}
