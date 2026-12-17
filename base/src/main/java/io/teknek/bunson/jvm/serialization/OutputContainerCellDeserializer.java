/*
 *  Copyright 2014 TWO SIGMA OPEN SOURCE, LLC
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.teknek.bunson.jvm.serialization;

import io.teknek.bunson.jvm.object.OutputContainer;
import io.teknek.bunson.jvm.object.OutputContainerCell;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

public class OutputContainerCellDeserializer extends OutputContainerDeserializer {

  public OutputContainerCellDeserializer(BunsonObjectConverter p) {
    super(p);
  }

  @Override
  protected OutputContainer createOutputContainer(List<Object> items, List<String> labels) {
    return new OutputContainerCell(items, labels);
  }


  @Override
  protected void addKnownBunsonType(){
    parent.addKnownBunsonType("OutputContainerCell");
  }


  @Override
  public boolean canBeUsed(JsonNode n) {
    return n.has("type") && n.get("type").asText().equals("OutputContainerCell");
  }
}