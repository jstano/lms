package com.stano.planner.engine.main.loader.standardset;

import com.stano.planner.engine.entities.PropertyDataKey;
import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.loader.StandardSetDynamicDataLoader;
import com.stano.planner.engine.repositories.PropertyDAO;
import com.stano.planner.engine.repositories.PropertyDataDAO;
import com.stano.planner.engine.repositories.StandardSetDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StandardSetLoader {

   @Autowired private StandardSetDAO standardSetDAO;
   @Autowired private PropertyDAO propertyDAO;
   @Autowired private PropertyDataDAO propertyDataDAO;
   @Autowired private StandardSetDynamicDataLoader standardSetDynamicDataLoader;

   public void load(GenerateLaborDTO generateLaborDTO, PlannerModel plannerModel) {
      plannerModel.setPropertyDataEnabledDynamicStandardSets(propertyDataDAO.getValueAsBoolean(propertyDAO.findById(generateLaborDTO.getPropertyID()),
                                                                                               PropertyDataKey.enableDynamicStandardSets,
                                                                                               (Boolean)PropertyDataKey.enableDynamicStandardSets.getDefaultValue()));

      if (!generateLaborDTO.isGenerateWithDynamicStandardSets()) {
         plannerModel.setStandardSet(standardSetDAO.findByID(generateLaborDTO.getStandardSetID()));
      }
      plannerModel.setDynamicStandardSetsMode(generateLaborDTO.isGenerateWithDynamicStandardSets());
      if (generateLaborDTO.isGenerateWithDynamicStandardSets()) {
         standardSetDynamicDataLoader.loadDynamicRanges(plannerModel);
      }
   }
}
