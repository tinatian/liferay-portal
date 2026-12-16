/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.upgrade.v7_1_4;

import com.liferay.portal.kernel.util.PortalUtil;

/**
 * @author Tina Tian
 */
public class DDMTemplateScriptUpgradeProcess
	extends com.liferay.dynamic.data.mapping.internal.upgrade.v7_1_3.
				DDMTemplateScriptUpgradeProcess {

	@Override
	protected void doUpgrade() throws Exception {
		long classNameId = PortalUtil.getClassNameId(
			"com.liferay.commerce.order.content.web.internal.portlet." +
				"CommerceOrderContentPortlet");

		upgradeScripts(
			classNameId, _SCRIPT_NEW, _SCRIPT_OLD, "templateId", "DDMTemplate",
			" and templateKey = 'MY-SUBSCRIPTION'");
		upgradeScripts(
			classNameId, _SCRIPT_NEW, _SCRIPT_OLD, "templateVersionId",
			"DDMTemplateVersion",
			" and templateId in (select templateId from DDMTemplate where " +
				"templateKey = 'MY-SUBSCRIPTION')");
	}

	private static final String _SCRIPT_NEW =
		"cpDefinition = commerceOrderItem.getCPDefinition()";

	private static final String _SCRIPT_OLD =
		"cpInstance = commerceOrderItem.fetchCPInstance()\n\t\t\t" +
			"cpDefinition = cpInstance.getCPDefinition()";

}