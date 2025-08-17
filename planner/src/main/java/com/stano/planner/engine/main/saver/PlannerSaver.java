package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.entities.JobLaborData;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.main.PlannerModel;

import java.util.List;

public interface PlannerSaver {

   void saveSalariedHours(PlannerModel plannerModel, List<JobLaborData> jobLaborDataList);

   List<WorkContent> saveWorkContent(PlannerModel plannerModel, List<WorkContent> workContentList);

   void savePlannedShifts(PlannerModel plannerModel, List<PlannedShift> plannedShifts);

   void saveWorkContentLogs(PlannerModel plannerModel);

   void evictAllWorkContents(List<WorkContent> workContents);

   void deletePlannedShifts(List<PlannedShift> plannedShiftsToDelete);
}
