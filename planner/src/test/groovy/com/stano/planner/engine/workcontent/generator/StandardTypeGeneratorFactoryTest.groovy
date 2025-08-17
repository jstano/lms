package com.stano.planner.engine.workcontent.generator

import com.stano.planner.engine.entities.StandardType
import com.stano.planner.engine.workcontent.kbirelated.KBIRelatedGenerator
import com.stano.planner.engine.workcontent.none.NoneGenerator
import com.stano.planner.engine.workcontent.salaried.SalariedGenerator
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedGenerator
import spock.lang.Specification

public class StandardTypeGeneratorFactoryTest extends Specification {

   def "test interface"() {

      def flowedGenerator = Mock(KBIRelatedGenerator)
      def salariedGenerator = Mock(SalariedGenerator)
      def simpleNonFlowedGenerator = Mock(SimpleNonFlowedGenerator)

      def standardTypeGeneratorFactory = new StandardTypeGeneratorFactory()
      standardTypeGeneratorFactory.kbiRelatedGenerator = flowedGenerator
      standardTypeGeneratorFactory.salariedGenerator = salariedGenerator
      standardTypeGeneratorFactory.simpleNonFlowedGenerator = simpleNonFlowedGenerator

      expect:
      generatorClass.isAssignableFrom(standardTypeGeneratorFactory.getGenerator(standardType).class)

      where:
      standardType                   | generatorClass
      StandardType.SALARIED          | SalariedGenerator
      StandardType.KBI_RELATED       | KBIRelatedGenerator
      StandardType.NONE              | NoneGenerator
      StandardType.SIMPLE_NON_FLOWED | SimpleNonFlowedGenerator
   }
}
