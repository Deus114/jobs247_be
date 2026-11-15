package com.recruitment.support;

import org.testcontainers.DockerClientFactory;

public final class TestcontainersSupport {

	private TestcontainersSupport() {
	}

	public static boolean isDockerAvailable() {
		try {
			DockerClientFactory.instance().client();
			return true;
		} catch (Throwable ex) {
			return false;
		}
	}
}
