#!/bin/bash

# Exception
cat > src/main/java/com/bookmyshow/exception/BookingException.java << 'EOF'
package com.bookmyshow.exception;

public class BookingException extends RuntimeException {
    public BookingException(String message) {
        super(message);
    }
    
    public BookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
EOF

# .gitignore
cat > .gitignore << 'EOF'
target/
*.iml
.idea/
.vscode/
.DS_Store
*.log
*.class
EOF

# logback.xml
cat > src/main/resources/logback.xml << 'EOF'
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="STDOUT" />
    </root>
    
    <logger name="com.bookmyshow" level="DEBUG" />
</configuration>
EOF

echo "Created config files"
