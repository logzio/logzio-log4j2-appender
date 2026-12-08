package io.logz.log4j2;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.junit.Test;

import static io.logz.test.MockLogzioBulkListener.LogRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs in its own Surefire execution with OpenTelemetry removed from the test classpath, because the published
 * appender does not bring the sender's OpenTelemetry dependencies to the application.
 */
public class LogzioAppenderWithoutOpenTelemetryTest extends BaseLog4jAppenderTest {

    @Test
    public void logsAreSentWhenOpenTelemetryContextIsEnabledButOpenTelemetryIsMissing() {
        assertThatThrownBy(() -> Class.forName("io.opentelemetry.api.trace.Span"))
                .as("this test must run without OpenTelemetry on the classpath")
                .isInstanceOf(ClassNotFoundException.class);

        String token = "noOtelToken";
        String type = "noOtelType" + random(8);
        String loggerName = "noOtelLogger" + random(8);
        int drainTimeout = 1;
        String message = "Test log without OpenTelemetry on the classpath - " + random(5);

        LogzioAppender.Builder logzioAppenderBuilder = new LogzioAppender.Builder().setAddOpentelemetryContext(true);
        Logger testLogger = getLogger(logzioAppenderBuilder, loggerName, token, type, drainTimeout);

        testLogger.info(message);
        sleepSeconds(drainTimeout * 2);

        mockListener.assertNumberOfReceivedMsgs(1);
        LogRequest logRequest = mockListener.assertLogReceivedByMessage(message);
        mockListener.assertLogReceivedIs(logRequest, token, type, loggerName, Level.INFO.name());
        assertThat(logRequest.getStringFieldOrNull("trace_id")).isNull();
    }
}
