package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.hibernate.SQLRestrictions;
import com.unifocus.tbx.hibernate.transformers.BeanConstructorResultTransformer;
import com.unifocus.watson.common.enums.PlanType;
import com.unifocus.watson.server.dao.PlannedShiftDAO;
import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Restrictions;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Component
@Scope("prototype")
public class OriginalProjectedHoursLoader {

   @Autowired
   private PlannedShiftDAO plannedShiftDAO;

   @SuppressWarnings("unchecked")
   public List<Results> loadOriginalProjectedHoursByJobAndDate(int propertyId, Collection<Integer> jobIDs, DateRange dateRange) {

      if (jobIDs.isEmpty()) {
         return new ArrayList<Results>();
      }

      Criteria criteria = plannedShiftDAO.createCriteria()
                                         .setProjection(Projections.projectionList()
                                                                   .add(Projections.groupProperty("job.id"))
                                                                   .add(Projections.groupProperty("shiftDate"))
                                                                   .add(Projections.sum("duration")))
                                         .setResultTransformer(new BeanConstructorResultTransformer(Results.class))
                                         .add(SQLRestrictions.eqNumber("propertyId", propertyId))
                                         .add(Restrictions.in("job.id", jobIDs))
                                         .add(SQLRestrictions.betweenDates("shiftDate", dateRange.getStartDate(), dateRange.getEndDate()))
                                         .add(SQLRestrictions.eqString("shiftType", PlanType.ORIGINAL.getCode()))
                                         .addOrder(Order.asc("shiftDate"));

      return criteria.list();
   }

   public static class Results {

      private final int jobID;
      private final LocalDate shiftDate;
      private final double hours;

      public Results(int jobID, LocalDate shiftDate, double hours) {

         this.jobID = jobID;
         this.shiftDate = shiftDate;
         this.hours = hours;
      }

      public int getJobID() {

         return jobID;
      }

      public LocalDate getShiftDate() {

         return shiftDate;
      }

      public double getHours() {

         return hours;
      }
   }
}
