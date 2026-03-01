package org.application.taskmanager.aop;

import org.application.taskmanager.repository.entities.tasks.FragmentedTask;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

@Aspect
@Component
public class AspectLogging {
    private static final Logger LOGGER = LoggerFactory.getLogger(AspectLogging.class);
    private static File loggers;

    @Before("execution(* org.application.taskmanager.controllers.ControllersTask.*(..))")
    public void beforeControllersExecute(JoinPoint joinPoint) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Log info message: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    "user operation was called",
                    timeNow);
            LOGGER.info(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Before("execution(* org.application.taskmanager.repository.dao.*.*(..))")
    public void beforeDaoExecute(JoinPoint joinPoint) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Log info message: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    "the database has been accessed",
                    timeNow);
            LOGGER.info(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Pointcut("execution(* org.application.taskmanager.applicationLogic.LogicInterface.setIntoAspectMethod(..)) && args(message))")
    public void setIntoMethod(String message) {
    }

    @Before(value = "setIntoMethod(message)", argNames = "joinPoint,message")
    public void beforeExceptionServiceTask(JoinPoint joinPoint, String message) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Exception message in Service Task: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    message,
                    timeNow);
            LOGGER.warn(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Before("execution(* org.application.taskmanager.applicationLogic.LogicInterface.setAspect(String)) && args(message))")
    public void beforeExceptionServiceTime(JoinPoint joinPoint, String message) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Exception message in Service Time: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    message,
                    timeNow);
            LOGGER.warn(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @Before("execution(* org.application.taskmanager.applicationLogic.LogicInterface.loggerPlanning(..)) && args(fragmentedTasks)")
    public void beforeLoggerPlanning(JoinPoint joinPoint, ArrayList<FragmentedTask> fragmentedTasks) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Log flash info: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    Arrays.toString(fragmentedTasks.toArray(new FragmentedTask[0])),
                    timeNow);
            LOGGER.info(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @After("execution(public * org.application.taskmanager.applicationLogic.ServiceTask.*(..))")
    public void afterServiceTaskExecute(JoinPoint joinPoint) {
        try {
            if (!joinPoint.getSignature().getName().contains("setIntoAspectMethod") || !joinPoint.getSignature().getName().contains("loggerPlanning")) {
                String timeNow = LocalDateTime.now().toString();
                String logMessage = String.format("Log debug message: %s.%s: %s; Time: %s",
                        joinPoint.getTarget().getClass().getSimpleName(),
                        joinPoint.getSignature().getName(),
                        "service task method was called",
                        timeNow);
                LOGGER.debug(logMessage);
                writeLogInFile(logMessage);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @After("execution(public * org.application.taskmanager.applicationLogic.ServiceTime.*(..))")
    public void afterServiceTimeExecute(JoinPoint joinPoint) {
        try {
            if (!joinPoint.getSignature().getName().contains("setAspect")) {
                String timeNow = LocalDateTime.now().toString();
                String logMessage = String.format("Log debug message: %s.%s: %s; Time: %s",
                        joinPoint.getTarget().getClass().getSimpleName(),
                        joinPoint.getSignature().getName(),
                        "service time method was called",
                        timeNow);
                LOGGER.debug(logMessage);
                writeLogInFile(logMessage);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    @AfterThrowing(pointcut = "execution(* org.application.taskmanager.repository.dao.*.*(..))",
            throwing = "e")
    public void afterThrowing(JoinPoint joinPoint, Exception e) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("PostgreSQL exception: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    e.getMessage(),
                    timeNow);
            LOGGER.warn(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    @AfterThrowing(pointcut = "execution(* org.application.taskmanager.controllers.ControllersTask.*(..))",
            throwing = "e")
    public void afterThrowingController(JoinPoint joinPoint, Exception e) {
        try {
            String timeNow = LocalDateTime.now().toString();
            String logMessage = String.format("Controller problem: %s.%s: %s; Time: %s",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    e.getMessage(),
                    timeNow);
            LOGGER.error(logMessage);
            writeLogInFile(logMessage);
        } catch (Exception ex) {
            LOGGER.error(ex.getMessage(), ex);
        }
    }

    private void writeLogInFile(String logInFile) throws IOException {
        if (loggers != null) {
            if (loggers.exists()){
                write(loggers, logInFile);
            }
        } else {
            String userHome = System.getProperty("user.home");
            StringBuilder documentsPath = new StringBuilder(userHome + File.separator);
            String[] possibleNames = {
                    "Documents",      // Английский, французский
                    "Документы",      // Русский
                    "Dokumente",      // Немецкий
                    "Documentos",     // Испанский, португальский
                    "Documenti",      // Итальянский
                    "文档",           // Китайский
                    "ドキュメント",    // Японский
                    "Belgeler",       // Турецкий
                    "Dokumenty"       // Польский, чешский
            };

            for (String name : possibleNames) {
                File docs = new File(userHome, name);
                if (docs.exists() && docs.isDirectory()) {
                    try {
                        documentsPath.append(name).append(File.separator).append("Task manager documents");
                        Path path = Paths.get(documentsPath.toString());
                        Files.createDirectories(path);
                        documentsPath.append(File.separator).append("loggers.txt");
                        loggers = new File(documentsPath.toString());
                        if (loggers.createNewFile()) {
                            write(loggers, logInFile);
                        } else if (loggers.exists()) {
                            write(loggers, logInFile);
                        } else throw new IOException("loggers.createNewFile() failed");
                    } catch (Exception e) {
                        LOGGER.error(e.getMessage(), e);
                    }
                }
            }
        }
    }

    private void write(File file, String content) throws IOException {
        try (FileWriter fw = new FileWriter(file, true)) {
            if (content != null) {
                fw.write(content);
                fw.write("\r\n");
            }
        }
    }
}
