package com.stano.planner.engine.main.loader.sharewith;

import com.stano.planner.engine.entities.ShareWithSchedule;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.ShareWithScheduleDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShareWithLoader {

   @Autowired
   protected ShareWithScheduleDAO shareWithScheduleDAO;


   public List<ShareWithSchedule> findAll() {

      return shareWithScheduleDAO.findAll();
   }

   public void load(PlannerModel plannerModel) {

      List<ShareWithSchedule> sharedSchedules = shareWithScheduleDAO.findByJobIds(plannerModel.getLaborStructure().getJobs());
      plannerModel.getShareWithScheduleStructure().getShareWithScheduleList().addAll(sharedSchedules);
   }


}
