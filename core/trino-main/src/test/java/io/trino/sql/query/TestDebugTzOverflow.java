/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.trino.sql.query;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

@TestInstance(PER_CLASS)
public class TestDebugTzOverflow
{
    private final QueryAssertions assertions = new QueryAssertions();

    @AfterAll
    public void teardown()
    {
        assertions.close();
    }

    @Test
    public void debug()
    {
        String[] queries = {
                "SELECT CAST(TIMESTAMP '+294247-01-10 04:00:54.775999999999 UTC' AS TIMESTAMP(9))",
                "SELECT CAST(TIMESTAMP '+294247-01-10 04:00:54.775999999999 UTC' AS TIMESTAMP(3))",
                "SELECT CAST(TIMESTAMP '+294247-01-10 04:00:54.775807999 UTC' AS TIMESTAMP(9))",
        };
        for (String sql : queries) {
            Object result;
            try {
                result = assertions.execute(sql).getMaterializedRows().get(0).getField(0);
            }
            catch (RuntimeException e) {
                result = "ERROR: " + e.getMessage();
            }
            System.out.println("DEBUG-RESULT: " + result + " <- " + sql);
        }
    }
}
