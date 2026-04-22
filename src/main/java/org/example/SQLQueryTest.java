package org.example;

import java.sql.SQLException;

public class SQLQueryTest {


	public static void main(String[] args) throws SQLException {
		SQLQueryTest sqlQueryTest = new SQLQueryTest();


		System.out.println(sqlQueryTest.makeStatisticsHQLQueryForIFExcel("2024052700", "2024060223", "yyyyMMddHH",
				"AAA", new String[] {"SY3"}, new String[] {"aa"}, "ALL", null, "R", "IN"));

	}


	protected StringBuilder makeStatisticsHQLQueryForIFExcel(String fromDate, String toDate, String dateFormatStr,
			String orgCd, String[] sysCd, String[] ifNm, String ifId, String[] esbNode, String ifMethod,
			String inOutType) throws SQLException {


		StringBuilder hql = new StringBuilder();
		hql.append("SELECT ");
		hql.append("	im.org_nm, ");
		hql.append("	im.if_id, ");
		hql.append("	im.if_nm, ");
		hql.append("	SUM(CASE WHEN total_cnt IS NULL THEN 0 ELSE total_cnt END) AS total , ");
		hql.append("	SUM(CASE WHEN success_cnt IS NULL THEN 0 ELSE success_cnt END) AS success , ");
		hql.append("	SUM(CASE WHEN fail_cnt IS NULL THEN 0 ELSE fail_cnt END) AS fail , ");
		hql.append("	MIN(CASE WHEN min_time IS NULL THEN 0 ELSE min_time END) AS min_time , ");
		hql.append("	MAX(CASE WHEN max_time IS NULL THEN 0 ELSE max_time END) AS max_time , ");
		hql.append("	ROUND(AVG(CASE WHEN avg_time IS NULL THEN 0 ELSE avg_time END), 0) AS avg_time ");
		hql.append("FROM (SELECT ");
		hql.append("	    if_id, ");
		hql.append("	    if_nm, ");
		hql.append("	    CASE ");
		hql.append("	        WHEN req_org_cd = 'megaware' THEN (SELECT org_nm FROM org_cd_mng WHERE org_cd = res_org_cd) ");
		hql.append("	        ELSE (SELECT org_nm FROM org_cd_mng WHERE org_cd = req_org_cd) ");
		hql.append("	    END AS org_nm ");
		hql.append("	FROM IF_META ");
		hql.append("	WHERE 1=1 ");

		// IF_NM, IF_ID
		if (ifNm != null && ifNm.length > 0) {
			hql.append(
					"	AND if_nm IN (:ifNm)   ");
		}
		if (StringUtil.isNotEmpty(ifId)) {
			hql.append("	AND if_id LIKE :ifId   ");
		}

		// ORG_CD, IN/OUT
		if (StringUtil.isNotEmpty(inOutType) && inOutType.equals("IN")) {
			if (StringUtil.isNotEmpty(orgCd) && !orgCd.equals("ALL")) {
				if ("megaware".equals(orgCd)) {
					hql.append("	AND res_org_cd = :orgCd ");
				} else {
					hql.append("	AND req_org_cd = :orgCd ");
				}
			}
			if (sysCd != null && sysCd.length > 0) { // StringUtil.isNotEmpty(sysCd) && !sysCd.equals("ALL"))
				if (StringUtil.isEmpty(orgCd) || orgCd.equals("ALL") || (StringUtil.isNotEmpty(orgCd) && "megaware".equals(orgCd))) {
					hql.append("	AND res_sys_cd IN (:sysCd) ");
				} else {
					hql.append("	AND req_sys_cd IN (:sysCd) ");
				}
			}
		}
		if (StringUtil.isNotEmpty(inOutType) && inOutType.equals("OUT")) {
			if (StringUtil.isNotEmpty(orgCd) && !orgCd.equals("ALL")) {
				if ("megaware".equals(orgCd)) {
					hql.append("	AND req_org_cd = :orgCd ");
				} else {
					hql.append("	AND res_org_cd = :orgCd ");
				}
			}
			if (sysCd != null && sysCd.length > 0) { // StringUtil.isNotEmpty(sysCd) && !sysCd.equals("ALL"))
				if (StringUtil.isEmpty(orgCd) || orgCd.equals("ALL") || (StringUtil.isNotEmpty(orgCd) && "megaware".equals(orgCd))) {
					hql.append("	AND req_sys_cd IN (:sysCd) ");
				} else {
					hql.append("	AND res_sys_cd IN (:sysCd) ");
				}
			}
		} else {
			if (StringUtil.isNotEmpty(orgCd) && !orgCd.equals("ALL")) {
				hql.append("	AND ( req_org_cd = :orgCd OR res_org_cd = :orgCd) ");
			}
			if (sysCd != null && sysCd.length > 0) { // StringUtil.isNotEmpty(sysCd) && !sysCd.equals("ALL"))
				hql.append("	AND (req_sys_cd IN (:sysCd) OR res_sys_cd IN (:sysCd) ) ");
			}
		}

		// IF_METHOD_CO
		if (StringUtil.isNotEmpty(ifMethod) && !ifMethod.equals("ALL")) {
			hql.append("	AND if_method_cd = :ifMethod ");
		}

		hql.append(") im ");
		hql.append("LEFT JOIN (" );
		hql.append("	SELECT if_id, total_cnt, success_cnt, fail_cnt, min_time, max_time, avg_time ");

		// dateFormatStr
		if (dateFormatStr.equals("yyyyMMddHH")) {
			hql.append("	FROM event_hour_stat ");
		} else {
			hql.append("	FROM event_stat ");
		}

		// PRCS_DATE
		hql.append("	WHERE prcs_date between :fromDate AND :toDate ");

		// NODE
		if (esbNode != null && esbNode.length > 0) { // StringUtil.isNotEmpty(esbNode) && !esbNode.equals("ALL"))
			hql.append("	AND node IN (:esbNode)  ");
		}
		hql.append(") es ");
		hql.append("ON im.if_id = es.if_id ");
		hql.append("GROUP BY im.org_nm, im.if_id, im.if_nm ");
		hql.append("ORDER BY im.org_nm,	im.if_id ");

		return hql;
/*		SQLQuery hQuery = session.createSQLQuery(hql.toString());

		hQuery.addScalar("org_nm", StringType.INSTANCE);
		hQuery.addScalar("if_id", StringType.INSTANCE);
		hQuery.addScalar("if_nm", StringType.INSTANCE);
		hQuery.addScalar("prcs_date", LongType.INSTANCE);
		hQuery.addScalar("total", BigDecimalType.INSTANCE);
		hQuery.addScalar("success", BigDecimalType.INSTANCE);
		hQuery.addScalar("fail", BigDecimalType.INSTANCE);
		hQuery.addScalar("prcs_sum", BigDecimalType.INSTANCE);
		hQuery.addScalar("min_time", BigDecimalType.INSTANCE);
		hQuery.addScalar("max_time", BigDecimalType.INSTANCE);
		hQuery.addScalar("avg_time", BigDecimalType.INSTANCE);

		if (dateFormatStr.equals("yyyyMMddHH")) {
			long condStartDate = NumberUtils.toLong(DateUtil.getDateFormat(fromDate, "yyyyMMddHH"));
			hQuery.setLong("fromDate", condStartDate);
			long condToDate = NumberUtils.toLong(DateUtil.getDateFormat(toDate, "yyyyMMddHH"));
			hQuery.setLong("toDate", condToDate);
		} else {
			long condStartDate = NumberUtils.toLong(DateUtil.getDateFormat(fromDate, "yyyyMMdd"));
			hQuery.setLong("fromDate", condStartDate);
			long condToDate = NumberUtils.toLong(DateUtil.getDateFormat(toDate, "yyyyMMdd"));
			hQuery.setLong("toDate", condToDate);
		}
		if (StringUtil.isNotEmpty(orgCd) && !orgCd.equals("ALL")) {
			hQuery.setParameter("orgCd", orgCd);
		}
		if (sysCd != null && sysCd.length > 0) // StringUtil.isNotEmpty(sysCd) && !sysCd.equals("ALL"))
		{
			hQuery.setParameterList("sysCd", sysCd);
		}
		if (ifNm != null && ifNm.length > 0) { // StringUtil.isNotEmpty(ifNm) && !ifNm.equals("ALL"))
			hQuery.setParameterList("ifNm", ifNm);
		}
		if (StringUtil.isNotEmpty(ifId)) {
			hQuery.setParameter("ifId", "%" + ifId.trim() + "%");
		}

		if (esbNode != null && esbNode.length > 0) { // StringUtil.isNotEmpty(esbNode) && !esbNode.equals("ALL"))
			hQuery.setParameterList("esbNode", esbNode);
		}

		if (StringUtil.isNotEmpty(ifMethod) && !ifMethod.equals("ALL")) {
			hQuery.setParameter("ifMethod", ifMethod);
		}

		return hQuery;*/
	}

}
