package com.unifocus.watson.server.scheduler.engine.process;

import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.watson.common.enums.EmployeeType;
import com.unifocus.watson.server.scheduler.engine.io.RegularScheduleLoader;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedules;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.regularschedules.RegularScheduleGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PermanentScheduleProcess {

   @Autowired
   private RegularScheduleLoader regularScheduleLoader;

   @Autowired
   private RegularScheduleGenerator regularScheduleGenerator;

   public void schedulePermanentEmployees(ScheduleModel scheduleModel) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_schedulingPermanentEmployees"));

      RegularSchedules regularSchedules = regularScheduleLoader.loadRegularSchedules(scheduleModel, EmployeeType.PERMANENT);

      regularScheduleGenerator.scheduleEmployees(scheduleModel, regularSchedules);
   }
}
