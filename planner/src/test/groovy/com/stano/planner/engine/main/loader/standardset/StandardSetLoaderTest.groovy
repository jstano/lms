package com.stano.planner.engine.main.loader.standardset

import com.stano.planner.engine.main.GenerateLaborDTO
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.loader.StandardSetDynamicDataLoader
import com.stano.planner.engine.entities.PropertyDataKey
import com.stano.planner.engine.repositories.PropertyDAO
import com.stano.planner.engine.repositories.PropertyDataDAO
import com.stano.planner.engine.repositories.StandardSetDAO
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.StandardSet
import spock.lang.Specification

public class StandardSetLoaderTest extends Specification {


   def generateLaborDTO = new GenerateLaborDTO(propertyID: 32, standardSetID: 100)
   def plannerModel = new PlannerModel()
   def standardSet = new StandardSet(ID: 400)
   def property = new Property(ID: 32, name: "Prop 32")

   def standardSetDAO = Mock(StandardSetDAO)
   def propertyDAO = Mock(PropertyDAO)
   def propertyDataDAO = Mock(PropertyDataDAO)
   def standardSetDynamicDataLoader = Mock(StandardSetDynamicDataLoader)
   def standardSetLoader = new StandardSetLoader()

   def setup() {

      propertyDAO.findByID(*_) >> {args ->
         assert args.size() == 1
         assert args[0] == generateLaborDTO.propertyID
         return property
      }

      standardSetLoader.standardSetDAO = standardSetDAO
      standardSetLoader.propertyDAO = propertyDAO
      standardSetLoader.propertyDataDAO = propertyDataDAO
      standardSetLoader.standardSetDynamicDataLoader = standardSetDynamicDataLoader
   }

   def "loads non-dynamic standard sets correctly "() {

      standardSetDAO.findByID(100) >> standardSet

      propertyDataDAO.getValueAsBoolean(*_) >> { args ->
         assert args.size() == 3
         assert args[0] == property
         assert args[1] == PropertyDataKey.enableDynamicStandardSets
         assert args[2] == (Boolean)PropertyDataKey.enableDynamicStandardSets.getDefaultValue()
         return false
      }

      when:
      standardSetLoader.load(generateLaborDTO, plannerModel)

      then:
      0 * standardSetDynamicDataLoader.loadDynamicRanges(*_)

      then:
      plannerModel.standardSet == standardSet
      !plannerModel.isPropertyDataEnabledDynamicStandardSets()
   }


   def "loads dynamic standard sets correctly "() {

      generateLaborDTO.generateWithDynamicStandardSets = true
      standardSetDAO.findByID(100) >> standardSet

      propertyDataDAO.getValueAsBoolean(*_) >> { args ->
         assert args.size() == 3
         assert args[0] == property
         assert args[1] == PropertyDataKey.enableDynamicStandardSets
         assert args[2] == (Boolean)PropertyDataKey.enableDynamicStandardSets.getDefaultValue()
         return true
      }

      when:
      standardSetLoader.load(generateLaborDTO, plannerModel)

      then:
      1 * standardSetDynamicDataLoader.loadDynamicRanges(*_) >> {args ->
         assert args.size() == 1
         assert args[0] == plannerModel
      }
      then:
      plannerModel.isPropertyDataEnabledDynamicStandardSets()
   }
}
