package sample;

import org.junit.jupiter.api.Test;

import infra.core.Ordered;

public class TheTests {
	@Test
	public void compilesAndRuns() {
		Ordered ordered = new Ordered() {
			@Override
			public int getOrder() {
				return 0;
			}
		};
	}
}
