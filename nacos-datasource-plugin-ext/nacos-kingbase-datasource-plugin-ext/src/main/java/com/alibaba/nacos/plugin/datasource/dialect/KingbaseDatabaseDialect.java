/*
 * Copyright 1999-2022 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.nacos.plugin.datasource.dialect;

import com.alibaba.nacos.plugin.datasource.constants.DatabaseTypeConstant;

/**
 * Microsoft SQL Server database dialect.
 * 务必确保表的主键为id。
 * Always make sure that the primary key of the table is "id".
 * @author QY Li
 */
public class KingbaseDatabaseDialect extends AbstractDatabaseDialect {
    @Override
    public String getType() {
        return DatabaseTypeConstant.KINGBASE;
    }

}
