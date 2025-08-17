package com.stano.planner.engine.main.loader.kbi

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.repositories.KBILaborConfigDAO
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.KBILaborConfig
import com.stano.planner.engine.entities.KBISet
import com.stano.planner.engine.entities.StandardSet
import spock.lang.Specification

class KBILaborConfigLoaderTest extends Specification {

   def 'kbiLaborConfigs are mapped correctly to the kbi id using the kbiSet from the planner models standardSet'() {
      KBISet kbiSet = new KBISet(id: 1)
      KBI kbiOne = new KBI(id: 2)
      KBI kbiTwo = new KBI(id: 3)
      KBILaborConfig kbiLaborConfigOne = new KBILaborConfig(kbiSet: kbiSet, kbi: kbiOne)
      KBILaborConfig kbiLaborConfigTwo = new KBILaborConfig(kbiSet: kbiSet, kbi: kbiTwo)
      KBILaborConfigDAO kbiLaborConfigDAO = Mock(KBILaborConfigDAO) {
         findAllForKBISet(kbiSet.getID()) >> [kbiLaborConfigOne, kbiLaborConfigTwo]
      }
      KBILaborConfigLoader kbiLaborConfigLoader = new KBILaborConfigLoader(kbiLaborConfigDAO)

      PlannerModel plannerModel = new PlannerModel(standardSet: new StandardSet(kbiSet: kbiSet))

      when:
      kbiLaborConfigLoader.load(plannerModel)

      then:
      plannerModel.kbiToKBILaborConfigMap == [ (kbiOne.getID()) : kbiLaborConfigOne,
                                               (kbiTwo.getID()) : kbiLaborConfigTwo]
   }
}
