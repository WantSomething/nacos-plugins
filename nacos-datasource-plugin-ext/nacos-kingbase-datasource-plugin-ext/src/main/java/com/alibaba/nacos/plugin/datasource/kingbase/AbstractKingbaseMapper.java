/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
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
package com.alibaba.nacos.plugin.datasource.kingbase;

import com.alibaba.nacos.plugin.datasource.constants.DatabaseTypeConstant;
import com.alibaba.nacos.plugin.datasource.mapper.AbstractMapper;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @author onewe
 */
public abstract class AbstractKingbaseMapper extends AbstractMapper {

	private static final Logger LOGGER = LoggerFactory.getLogger(AbstractKingbaseMapper.class);


	public AbstractKingbaseMapper() {
	}

	private static Map<String,String> COMMON_FUNCTIONS = defineCommonFunctionMap();

	/**
	 * <pre>
	 *  -----------------------定义公有函数-------------------------
	 *  在这里定义的是公有函数，没有必要必须在所有的数据库中存在，只保证在大部分数据库即可;
	 *  并且这里要将所有需要的函数全部定义上
	 *  </pre>
	 * @return 公有函数
	 */
	private static Map<String,String> defineCommonFunctionMap(){
		Map<String,String> map = Maps.newHashMap();
		// 需要获取到毫秒
		map.put("NOW()", "CURRENT_TIMESTAMP(3)");
		map.put("NOW(3)", "CURRENT_TIMESTAMP(3)");
		map.put("NOW(6)", "CURRENT_TIMESTAMP(6)");

		return map;
	}

	/**
	 * 获取函数
	 * @param functionName 函数名
	 * @return 返回数据库特定的函数形态
	 */
	public String getFunction(String functionName){
		String func = COMMON_FUNCTIONS.get(functionName);
		if(Objects.isNull(func)){
			throw new RuntimeException(String.format("function %s database dialect is not supported", functionName));
		}
		return func;
	}

	public String getDataSource() {
		return DatabaseTypeConstant.KINGBASE;
	}
}
