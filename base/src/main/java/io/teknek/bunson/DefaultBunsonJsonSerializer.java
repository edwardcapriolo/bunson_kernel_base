/*
 *  Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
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
package io.teknek.bunson;

import io.teknek.bunson.jvm.serialization.BasicObjectSerializer;
import io.teknek.bunson.jvm.serialization.BunsonObjectConverter;
import io.teknek.bunson.table.serializer.AutotranslationDefaultDeserializer;
import io.teknek.bunson.table.serializer.TableDisplayDeSerializer;

public class DefaultBunsonJsonSerializer extends BaseBunsonJsonSerializer {

  @Override
  protected BunsonObjectConverter createSerializer() {
    BasicObjectSerializer serializer = new BasicObjectSerializer();
    serializer.addTypeDeserializer(new TableDisplayDeSerializer(serializer));
    serializer.addTypeDeserializer(new AutotranslationDefaultDeserializer());
    return serializer;
  }
}
