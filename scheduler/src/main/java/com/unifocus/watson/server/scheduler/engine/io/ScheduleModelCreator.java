package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.watson.common.labor.planner.GenerateSchedulesParameters;
import com.unifocus.watson.server.dao.PropertyDAO;
import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ScheduleModelCreator {

   @Autowired
   private PropertyDAO propertyDAO;

   public ScheduleModel createScheduleModel(GenerateSchedulesParameters generateSchedulesParameters,
                                            Progress progress) {

      Property property = propertyDAO.findByID(generateSchedulesParameters.getPropertyID());

      return new ScheduleModel(property,
                               generateSchedulesParameters.getDateRange(),
                               progress);
   }
}
