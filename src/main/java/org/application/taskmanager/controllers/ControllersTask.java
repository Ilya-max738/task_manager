package org.application.taskmanager.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.application.taskmanager.applicationLogic.ServiceTask;
import org.application.taskmanager.applicationLogic.ServiceTime;
import org.application.taskmanager.controllers.dto.AddingTaskDto;
import org.application.taskmanager.controllers.dto.AddingTimeDto;
import org.application.taskmanager.controllers.dto.DeleteTaskDto;
import org.application.taskmanager.controllers.dto.PlannedTaskDto;
import org.application.taskmanager.repository.entities.time.Day;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/api/tasks")
public class ControllersTask {
    private final ServiceTime  serviceTime;
    private final ServiceTask serviceTask;
    private final ApplicationContext applicationContext;

    @Autowired
    public ControllersTask(ServiceTask serviceTask,  ServiceTime serviceTime, ApplicationContext applicationContext) {
        this.serviceTask = serviceTask;
        this.serviceTime = serviceTime;
        this.applicationContext = applicationContext;
    }

    @PostMapping(value = "/addTask")
    @Operation(
            summary = "Добавить задачу в общий список задач",
            description = "Метод используется для составления общего списка задач, который хранится в " +
                    "локальной базе данных PostgreSQL. На этом уровне не происходит деление задачи на несколько " +
                    "фрагментов, также не происходит распределение фрагментов задач по дням. Суть заключается " +
                    "в том, что приложение проверяет введенные данные, создает содержание задачи и просто сохраняет " +
                    "их в базе данных. Для корректной работы приложения после обращения к текущему методу следует обращаться либо " +
                    "к \"process\", либо к \"updateAuto\". В противном случае для нормализации работы программы " +
                    "следует воспользоваться методом \"deleteAllSchemas\", который удалит все текущие таблицы " +
                    "и последовательности из базы данных, и перезапустить приложение."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно добавлена, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void addTask(@RequestBody AddingTaskDto  addingTaskDto){
        serviceTask.addTaskService(addingTaskDto);
    }

    @PostMapping("/process")
    @Operation(
            summary = "Произвести процесс распределения задач по дням",
            description = "Метод самостоятельно на основе указанных данных делит задачи на фрагменты, " +
                    "устанавливает приблизительное время выполнения для каждого фрагмента, используя " +
                    "разработанные алгоритмы, и распределяет фрагменты по дням, создавая соответствующие связи " +
                    "в базе данных. Для корректной работы приложения данный метод вызывается только после успешно " +
                    "завершенного метода \"addTask\". В противном случае нарушится логика работы программы. " +
                    "После метода \"process\" можно вывести результат выполнения метода с помощью \"showResult\", " +
                    "удалить задачу или добавить новую задачу, используя соответствующие методы: \"addTask\", " +
                    "\"delete\". Вызывать текущий метод повторно не рекомендуется."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "распределение прошло успешно, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void process(@RequestBody AddingTimeDto  addingTimeDto){
        List<Day> days = serviceTime.getReserveDays(addingTimeDto);
        serviceTime.reserve(days);
        serviceTask.planning(days);
    }

    @GetMapping("/showResult")
    @Operation(
            summary = "Вывести результат работы приложения",
            description = "Данный метод выводит в последовательном порядке дни, которые содержат " +
                    "распределенные в определенном порядке фрагменты задач с указанием срочности и важности." +
                    "В распределении фрагментов задач внутри дня метод использует \"Принцип Эйзенхауэра (матрица Эйзенхауэра)\"." +
                    " Метод выводит только краткую информацию о задаче с указанием названия, срока завершения задачи и " +
                    "временем, необходимым на выполнение этого фрагмента задачи. Данный метод не влияет на работу программы, а " +
                    "только делает запрос в базу данных и выводит информацию. После выполнения данного метода рекомендуется вызывать " +
                    "следующие методы: \"addTask\", \"delete\", \"getProblemTasks\", \"updateManual\"."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "информация успешно выведена, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public String showResult(@RequestParam LocalDate localDate){
        return serviceTask.getResult(localDate);
    }

    @PostMapping("/updateManual")
    @Operation(
            summary = "Самостоятельно добавить задачу",
            description = "Метод позволяет пользователям приложения самостоятельно добавить фрагмент задачи к " +
                    "общему уже распределенному списку. Так как метод не затрагивает систему автоматического распределения," +
                    "то пользователю следует самостоятельно указать примерное время выполнения задачи, дату выполнения, а также " +
                    "уровень важности и срочности. В дальнейшем при вызове методов, использующих систему автоматического распределения, " +
                    "данная задача будет в одинаковых условиях с другими фрагментами перераспределяться автоматически. " +
                    "Метод можно вызывать повторно. После вызова текущего метода приложение будет работать в штатном режиме."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Задача успешно добавлена в ручном режиме, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void updateManual(@RequestBody PlannedTaskDto plannedTaskDto){
        serviceTask.updateManual(plannedTaskDto);
    }

    @PostMapping("/updateAuto")
    @Operation(
            summary = "Произвести автоматическое распределение",
            description = "Метод необходимо выполнять в случае, если необходимо к уже имеющемуся списку распределенных " +
                    "задач добавить несколько новых задач. В таком случае необходимо придерживаться строгой последовательности: " +
                    "\"addTask\" -> \"updateAuto\". Для корректной работы приложения следует придерживаться " +
                    "вышеизложенному правилу, так как несоблюдение его может привести к утечке информации, либо к вынужденному " +
                    "удалению таблиц из базы данных. Рекомендуется после вызова данного метода проверить выполнение работы " +
                    "программы вызовом метода \"showResult\"."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "обновление прошло успешно, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void updateAuto(@RequestBody AddingTimeDto addingTimeDto){
        List<Day> days = serviceTime.getUpdatedDays(addingTimeDto);
        serviceTask.updateAuto(days);
    }

    @DeleteMapping("/delete")
    @Operation(
            summary = "Удалить задачу",
            description = "Метод позволяет удалить любую существующую задачу. Работа метода не зависит от состояния " +
                    "других методов и может выполнятся независимо от них. Удаление фрагмента не предусмотрено, следовательно " +
                    "при удалении задачи удалятся все ее фрагменты. После успешного удаления задачи происходит автоматическое " +
                    "перераспределение оставшихся задач с целью оптимизации текущего списка задач. Рекомендуется проверить результат " +
                    "выполнения метода вызовом метода \"showResult\"."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "задача успешно удалилась, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void deleteTask(@RequestBody DeleteTaskDto deleteTaskDto){
        serviceTask.deleteTask(deleteTaskDto);

    }

    @GetMapping("/getProblemTasks")
    @Operation(
            summary = "Вывести нераспределенные задачи",
            description = "С целью отладки логики приложения и контроля работы системы автоматического " +
                    "распределения, в слой контроллера был прописал данный метод. Рекомендуется использовать " +
                    "в случае, если возникли сомнения по поводу корректности работы программы."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Нераспределенные задачи успешно вывелись, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public String getProblemTasks(){
        return serviceTask.getProblemsFragment();
    }

    @DeleteMapping("/deleteAllSchemas")
    @Operation(
            summary = "Удалить все таблицы и последовательности",
            description = "Данный метод используется исключительно для восстановления корректной работы " +
                    "приложения и влечет за собой полную потерю данных. После вызова данного метода необходимо " +
                    "перезапустить приложение, в противном случает использование любого другого метода без " +
                    "перезапуска повлечет за собой потерю связи с базой данных."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Таблицы и последовательности успешно удалены, либо ошибка была перехвачена на уровне программы"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public void deleteAllSchemas(){
        serviceTask.clearOfDatabase();
    }

    @PostMapping("/shoutdown")
    @Operation(
            summary = "Безопасное завершение программы"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Приложение завершило работу"),
            @ApiResponse(responseCode = "400", description = "В работе программы возникла проблема, следует проверить логи"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    })
    public String shoutdown(){
        new Thread(()-> {
            try {
                Thread.sleep(1000);
                int exitCode = SpringApplication.exit(applicationContext, () -> 0);
                System.exit(exitCode);
            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.exit(1);
            }
        }).start();

        return "Application is coming to an end...";
    }
}


