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
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.alibaba.nacos.common.utils.NamespaceUtil;
import com.alibaba.nacos.common.utils.StringUtils;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.mapper.ConfigInfoMapper;
import com.alibaba.nacos.plugin.datasource.mapper.ext.WhereBuilder;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/***
 * @author onewe
 */
public class ConfigInfoMapperByKingbase extends AbstractKingbaseMapper
		implements ConfigInfoMapper {

	private static final String DATA_ID = "dataId";
	private static final String GROUP = "group";
	private static final String APP_NAME = "appName";
	private static final String CONTENT = "content";
	private static final String TENANT = "tenant";

	public ConfigInfoMapperByKingbase() {
	}

	public MapperResult findConfigInfoByAppFetchRows(MapperContext context) {
		String appName = (String)context.getWhereParameter("app_name");
		String tenantId = (String)context.getWhereParameter("tenantId");
		String sql = "SELECT id,data_id,group_id,tenant_id,app_name,content FROM config_info WHERE tenant_id LIKE ? AND app_name= ? LIMIT " + context.getStartRow() + "," + context.getPageSize();
		return new MapperResult(sql, CollectionUtils.list(new Object[]{tenantId, appName}));
	}

	public MapperResult getTenantIdList(MapperContext context) {
		String sql = "SELECT tenant_id FROM config_info WHERE tenant_id != '" + NamespaceUtil.getNamespaceDefaultId() + "' GROUP BY tenant_id LIMIT " + context.getStartRow() + "," + context.getPageSize();
		return new MapperResult(sql, Collections.emptyList());
	}

	public MapperResult getGroupIdList(MapperContext context) {
		String sql = "SELECT group_id FROM config_info WHERE tenant_id ='" + NamespaceUtil.getNamespaceDefaultId() + "' GROUP BY group_id LIMIT " + context.getStartRow() + "," + context.getPageSize();
		return new MapperResult(sql, Collections.emptyList());
	}

	public MapperResult findAllConfigKey(MapperContext context) {
		String sql = " SELECT data_id,group_id,app_name  FROM (  SELECT id FROM config_info WHERE tenant_id LIKE ? ORDER BY id LIMIT " + context.getStartRow() + "," + context.getPageSize() + " ) g, config_info t WHERE g.id = t.id  ";
		return new MapperResult(sql, CollectionUtils.list(new Object[]{context.getWhereParameter("tenantId")}));
	}

	public MapperResult findAllConfigInfoBaseFetchRows(MapperContext context) {
		String sql = "SELECT t.id,data_id,group_id,content,md5 FROM ( SELECT id FROM config_info ORDER BY id LIMIT " + context.getStartRow() + "," + context.getPageSize() + " ) g, config_info t  WHERE g.id = t.id ";
		return new MapperResult(sql, Collections.emptyList());
	}

	public MapperResult findAllConfigInfoFragment(MapperContext context) {
		String contextParameter = context.getContextParameter("needContent");
		boolean needContent = contextParameter != null && Boolean.parseBoolean(contextParameter);
		String sql = "SELECT id,data_id,group_id,tenant_id,app_name," + (needContent ? "content," : "") + "md5,gmt_modified,type,encrypted_data_key FROM config_info WHERE id > ? ORDER BY id ASC LIMIT " + context.getStartRow() + "," + context.getPageSize();
		return new MapperResult(sql, CollectionUtils.list(new Object[]{context.getWhereParameter("id")}));
	}

	public MapperResult findChangeConfigFetchRows(MapperContext context) {
		String tenant = (String)context.getWhereParameter("tenantId");
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String appName = (String)context.getWhereParameter("app_name");
		String tenantTmp = StringUtils.isBlank(tenant) ? "" : tenant;
		Timestamp startTime = (Timestamp)context.getWhereParameter("startTime");
		Timestamp endTime = (Timestamp)context.getWhereParameter("endTime");
		List<Object> paramList = new ArrayList();
		String sqlFetchRows = "SELECT id,data_id,group_id,tenant_id,app_name,type,md5,gmt_modified FROM config_info WHERE ";
		String where = " 1=1 ";
		if (!StringUtils.isBlank(dataId)) {
			where = where + " AND data_id LIKE ? ";
			paramList.add(dataId);
		}

		if (!StringUtils.isBlank(group)) {
			where = where + " AND group_id LIKE ? ";
			paramList.add(group);
		}

		if (!StringUtils.isBlank(tenantTmp)) {
			where = where + " AND tenant_id = ? ";
			paramList.add(tenantTmp);
		}

		if (!StringUtils.isBlank(appName)) {
			where = where + " AND app_name = ? ";
			paramList.add(appName);
		}

		if (startTime != null) {
			where = where + " AND gmt_modified >=? ";
			paramList.add(startTime);
		}

		if (endTime != null) {
			where = where + " AND gmt_modified <=? ";
			paramList.add(endTime);
		}

		return new MapperResult("SELECT id,data_id,group_id,tenant_id,app_name,type,md5,gmt_modified FROM config_info WHERE " + where + " AND id > " + context.getWhereParameter("lastMaxId") + " ORDER BY id ASC LIMIT " + 0 + "," + context.getPageSize(), paramList);
	}

	public MapperResult listGroupKeyMd5ByPageFetchRows(MapperContext context) {
		String sql = "SELECT t.id,data_id,group_id,tenant_id,app_name,md5,type,gmt_modified,encrypted_data_key FROM ( SELECT id FROM config_info ORDER BY id LIMIT " + context.getStartRow() + "," + context.getPageSize() + " ) g, config_info t WHERE g.id = t.id";
		return new MapperResult(sql, Collections.emptyList());
	}

	public MapperResult findConfigInfoBaseLikeFetchRows(MapperContext context) {
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String content = (String)context.getWhereParameter("content");
		String sqlFetchRows = "SELECT id,data_id,group_id,tenant_id,content FROM config_info WHERE ";
		String where = " 1=1 AND tenant_id='" + NamespaceUtil.getNamespaceDefaultId() + "' ";
		List<Object> paramList = new ArrayList();
		if (!StringUtils.isBlank(dataId)) {
			where = where + " AND data_id LIKE ? ";
			paramList.add(dataId);
		}

		if (!StringUtils.isBlank(group)) {
			where = where + " AND group_id LIKE ";
			paramList.add(group);
		}

		if (!StringUtils.isBlank(content)) {
			where = where + " AND content LIKE ? ";
			paramList.add(content);
		}

		return new MapperResult("SELECT id,data_id,group_id,tenant_id,content FROM config_info WHERE " + where + " LIMIT " + context.getStartRow() + "," + context.getPageSize(), paramList);
	}

	public MapperResult findConfigInfo4PageFetchRows(MapperContext context) {
		String tenant = (String)context.getWhereParameter("tenantId");
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String appName = (String)context.getWhereParameter("app_name");
		String content = (String)context.getWhereParameter("content");
		List<Object> paramList = new ArrayList();
		String sql = "SELECT id,data_id,group_id,tenant_id,app_name,content,type,encrypted_data_key FROM config_info";
		StringBuilder where = new StringBuilder(" WHERE ");
		where.append(" tenant_id=? ");
		paramList.add(tenant);
		if (StringUtils.isNotBlank(dataId)) {
			where.append(" AND data_id=? ");
			paramList.add(dataId);
		}

		if (StringUtils.isNotBlank(group)) {
			where.append(" AND group_id=? ");
			paramList.add(group);
		}

		if (StringUtils.isNotBlank(appName)) {
			where.append(" AND app_name=? ");
			paramList.add(appName);
		}

		if (!StringUtils.isBlank(content)) {
			where.append(" AND content LIKE ? ");
			paramList.add(content);
		}

		return new MapperResult("SELECT id,data_id,group_id,tenant_id,app_name,content,type,encrypted_data_key FROM config_info" + where + " LIMIT " + context.getStartRow() + "," + context.getPageSize(), paramList);
	}

	public MapperResult findConfigInfoBaseByGroupFetchRows(MapperContext context) {
		String sql = "SELECT id,data_id,group_id,content FROM config_info WHERE group_id=? AND tenant_id=? LIMIT " + context.getStartRow() + "," + context.getPageSize();
		return new MapperResult(sql, CollectionUtils.list(new Object[]{context.getWhereParameter("groupId"), context.getWhereParameter("tenantId")}));
	}

	public MapperResult findConfigInfoLike4PageFetchRows(MapperContext context) {
		String tenant = (String)context.getWhereParameter("tenantId");
		String dataId = (String)context.getWhereParameter("dataId");
		String group = (String)context.getWhereParameter("groupId");
		String appName = (String)context.getWhereParameter("app_name");
		String content = (String)context.getWhereParameter("content");
		String[] types = (String[])((String[])context.getWhereParameter("type"));
		WhereBuilder where = new WhereBuilder("SELECT id,data_id,group_id,tenant_id,app_name,content,encrypted_data_key,type FROM config_info");
		where.like("tenant_id", tenant);
		if (StringUtils.isNotBlank(dataId)) {
			where.and().like("data_id", dataId);
		}

		if (StringUtils.isNotBlank(group)) {
			where.and().like("group_id", group);
		}

		if (StringUtils.isNotBlank(appName)) {
			where.and().eq("app_name", appName);
		}

		if (StringUtils.isNotBlank(content)) {
			where.and().like("content", content);
		}

		if (!ArrayUtils.isEmpty(types)) {
			where.in("type", types);
		}

		where.limit(context.getStartRow(), context.getPageSize());
		return where.build();
	}

	public MapperResult findAllConfigInfoFetchRows(MapperContext context) {
		String sql = "SELECT t.id,data_id,group_id,tenant_id,app_name,content,md5  FROM (  SELECT id FROM config_info WHERE tenant_id LIKE ? ORDER BY id LIMIT ?,? ) g, config_info t  WHERE g.id = t.id ";
		return new MapperResult(sql, CollectionUtils.list(new Object[]{context.getWhereParameter("tenantId"), context.getStartRow(), context.getPageSize()}));
	}

}
