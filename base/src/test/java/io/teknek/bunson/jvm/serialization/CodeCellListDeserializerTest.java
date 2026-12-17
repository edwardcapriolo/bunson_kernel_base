/*
 *  Copyright 2017 TWO SIGMA OPEN SOURCE, LLC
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

import com.fasterxml.jackson.databind.ObjectMapper;
import io.teknek.bunson.CodeCell;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

public class CodeCellListDeserializerTest {

  @Test
  public void deserialize_resultObjectHasBunsonCodeCellList() throws Exception {
    //given
    ObjectMapper mapper = new ObjectMapper();
    String str =
            "[{\"type\":\"CodeCell\",\"execution_count\":null," +
                    "\"cell_type\":null,\"outputs\":null,\"metadata\":null,\"source\":null}," +
                    "{\"type\":\"CodeCell\",\"execution_count\":null,\"" +
                    "cell_type\":null,\"outputs\":null,\"metadata\":null,\"source\":null}]";
    BasicObjectSerializer boSerializer = new BasicObjectSerializer();
    boSerializer.addTypeDeserializer(new CodeCell.DeSerializer(boSerializer));
    BunsonCodeCellListDeserializer deserializer = new BunsonCodeCellListDeserializer(boSerializer);
    //when
    BunsonCodeCellList bkList = (BunsonCodeCellList) deserializer.deserialize(
            mapper.getFactory().createParser(str), null);
    //then
    Assertions.assertThat(bkList).isNotNull();
    Assertions.assertThat(bkList.theList.size()).isEqualTo(2);
  }

}
