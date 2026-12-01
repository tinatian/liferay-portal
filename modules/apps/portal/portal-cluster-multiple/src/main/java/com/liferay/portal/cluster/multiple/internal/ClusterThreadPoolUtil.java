/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.cluster.multiple.internal;

import com.liferay.petra.concurrent.NoticeableExecutorService;
import com.liferay.petra.concurrent.NoticeableThreadPoolExecutor;
import com.liferay.petra.concurrent.ThreadPoolHandlerAdapter;
import com.liferay.petra.executor.PortalExecutorManager;
import com.liferay.petra.lang.CentralizedThreadLocal;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.NamedThreadFactory;
import com.liferay.portal.kernel.util.PortalClassLoaderUtil;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author Tina Tian
 */
public class ClusterThreadPoolUtil {

	public static NoticeableExecutorService createNoticeableExecutorService(
		String name, int maxSize, int maxQueueSize,
		PortalExecutorManager portalExecutorManager) {

		NoticeableThreadPoolExecutor noticeableThreadPoolExecutor =
			new NoticeableThreadPoolExecutor(
				1, maxSize, 60L, TimeUnit.SECONDS,
				new LinkedBlockingQueue<>(maxQueueSize),
				new NamedThreadFactory(
					name, Thread.NORM_PRIORITY,
					PortalClassLoaderUtil.getClassLoader()),
				new ThreadPoolExecutor.AbortPolicy(),
				new ThreadPoolHandlerAdapter() {

					@Override
					public void afterExecute(
						Runnable runnable, Throwable throwable) {

						CentralizedThreadLocal.
							clearShortLivedCentralizedThreadLocals();
					}

				});

		NoticeableExecutorService oldNoticeableExecutorService =
			portalExecutorManager.registerPortalExecutor(
				name, noticeableThreadPoolExecutor);

		if (oldNoticeableExecutorService != null) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					"Abort creating a new thread pool for " + name +
						" and reuse previous one");
			}

			noticeableThreadPoolExecutor.shutdownNow();

			return oldNoticeableExecutorService;
		}

		return noticeableThreadPoolExecutor;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ClusterThreadPoolUtil.class);

}