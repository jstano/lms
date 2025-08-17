package com.stano.planner.engine.main.loader.forecaststructure;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.RevenueCenter;
import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.ForecastStructure;
import com.stano.planner.engine.repositories.KBIDAO;
import com.stano.planner.engine.repositories.RevenueCenterDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ForecastStructureLoader {

   @Autowired private KBIDAO kbiDAO;
   @Autowired private RevenueCenterDAO revenueCenterDAO;

   public void load(GenerateLaborDTO generateLaborDTO,
                    PlannerModel plannerModel) {

      Property property = plannerModel.getProperty();

      List<KBI> kbiList = kbiDAO.findAllForProperty(property);
      List<RevenueCenter> revenueCenterList = revenueCenterDAO.findAllForProperty(property);

      plannerModel.setForecastStructure(new ForecastStructure(kbiList, revenueCenterList));
   }
}
