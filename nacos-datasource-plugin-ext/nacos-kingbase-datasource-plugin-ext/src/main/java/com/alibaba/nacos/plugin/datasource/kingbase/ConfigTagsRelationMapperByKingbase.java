/*
 * Copyright 1999-2023 Alibaba Group Holding Ltd.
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

import com.alibaba.nacos.common.utils.ArrayUtils;
import com.alibaba.nacos.common.utils.StringUtils;
import com.alibaba.nacos.plugin.datasource.mapper.ConfigTagsRelationMapper;
import com.alibaba.nacos.plugin.datasource.mapper.ext.WhereBuilder;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;

import java.util.ArrayList;
import java.util.List;

/***
 * @author onewe
 */
public class ConfigTagsRelationMapperByKingbase extends AbstractKingbaseMapper
		implements ConfigTagsRelationMapper {


	public MapperResult findConfigInfo4PageFetchRows(MapperContext context) {
		String tenant = (String)context.getWhereParameter("tenantId");
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String appName = (String)context.getWhereParameter("app_name");
		String content = (String)context.getWhereParameter("content");
		String[] tagArr = (String[])((String[])context.getWhereParameter("tagARR"));
		List<Object> paramList = new ArrayList();
		StringBuilder where = new StringBuilder(" WHERE ");
		String sql = "SELECT a.id,a.data_id,a.group_id,a.tenant_id,a.app_name,a.content FROM config_info  a LEFT JOIN config_tags_relation b ON a.id=b.id";
		where.append(" a.tenant_id=? ");
		paramList.add(tenant);
		if (StringUtils.isNotBlank(dataId)) {
			where.append(" AND a.data_id=? ");
			paramList.add(dataId);
		}

		if (StringUtils.isNotBlank(group)) {
			where.append(" AND a.group_id=? ");
			paramList.add(group);
		}

		if (StringUtils.isNotBlank(appName)) {
			where.append(" AND a.app_name=? ");
			paramList.add(appName);
		}

		if (!StringUtils.isBlank(content)) {
			where.append(" AND a.content LIKE ? ");
			paramList.add(content);
		}

		where.append(" AND b.tag_name IN (");

		for(int i = 0; i < tagArr.length; ++i) {
			if (i != 0) {
				where.append(", ");
			}

			where.append('?');
			paramList.add(tagArr[i]);
		}

		where.append(") ");
		return new MapperResult("SELECT a.id,a.data_id,a.group_id,a.tenant_id,a.app_name,a.content FROM config_info  a LEFT JOIN config_tags_relation b ON a.id=b.id" + where + " LIMIT " + context.getStartRow() + "," + context.getPageSize(), paramList);
	}

	public MapperResult findConfigInfoLike4PageFetchRows(MapperContext context) {
		String tenant = (String)context.getWhereParameter("tenantId");
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String appName = (String)context.getWhereParameter("app_name");
		String content = (String)context.getWhereParameter("content");
		String[] tagArr = (String[])((String[])context.getWhereParameter("tagARR"));
		String[] types = (String[])((String[])context.getWhereParameter("type"));
		WhereBuilder where = new WhereBuilder("SELECT a.id,a.data_id,a.group_id,a.tenant_id,a.app_name,a.content,a.type FROM config_info a LEFT JOIN config_tags_relation b ON a.id=b.id");
		where.like("a.tenant_id", tenant);
		if (StringUtils.isNotBlank(dataId)) {
			where.and().like("a.data_id", dataId);
		}

		if (StringUtils.isNotBlank(group)) {
			where.and().like("a.group_id", group);
		}

		if (StringUtils.isNotBlank(appName)) {
			where.and().eq("a.app_name", appName);
		}

		if (StringUtils.isNotBlank(content)) {
			where.and().like("a.content", content);
		}

		if (!ArrayUtils.isEmpty(tagArr)) {
			where.and().in("b.tag_name", tagArr);
		}

		if (!ArrayUtils.isEmpty(types)) {
			where.and().in("a.type", types);
		}

		where.limit(context.getStartRow(), context.getPageSize());
		return where.build();
	}
	
}
