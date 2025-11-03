> Task :compileJava
> Task :processResources UP-TO-DATE
> Task :classes
> Task :resolveMainClassName

> Task :bootRun
Standard Commons Logging discovery in action with spring-jcl: please remove commons-logging.jar from classpath in order to avoid potential conflicts

  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.5.7)

2025-11-03T08:00:36.444+05:30  INFO 19536 --- [reviewCollector] [           main] c.R.r.ReviewCollectorApplication         : Starting ReviewCollectorApplication using Java 21.0.8 with PID 19536 (D:\work\reviewCollector\build\classes\java\main started by karan in D:\work\reviewCollector)
2025-11-03T08:00:36.448+05:30  INFO 19536 --- [reviewCollector] [           main] c.R.r.ReviewCollectorApplication         : No active profile set, falling back to 1 default profile: "default"
2025-11-03T08:00:38.061+05:30  INFO 19536 --- [reviewCollector] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
2025-11-03T08:00:38.329+05:30  INFO 19536 --- [reviewCollector] [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 252 ms. Found 8 JPA repository interfaces.
2025-11-03T08:00:39.160+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port 8080 (http)
2025-11-03T08:00:39.178+05:30  INFO 19536 --- [reviewCollector] [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
2025-11-03T08:00:39.179+05:30  INFO 19536 --- [reviewCollector] [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/10.1.48]
2025-11-03T08:00:39.268+05:30  INFO 19536 --- [reviewCollector] [           main] o.a.c.c.C.[Tomcat].[localhost].[/]       : Initializing Spring embedded WebApplicationContext
2025-11-03T08:00:39.269+05:30  INFO 19536 --- [reviewCollector] [           main] w.s.c.ServletWebServerApplicationContext : Root WebApplicationContext: initialization completed in 2762 ms
Standard Commons Logging discovery in action with spring-jcl: please remove commons-logging.jar from classpath in order to avoid potential conflicts
2025-11-03T08:00:39.651+05:30  INFO 19536 --- [reviewCollector] [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
2025-11-03T08:00:39.738+05:30  INFO 19536 --- [reviewCollector] [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.6.33.Final
2025-11-03T08:00:39.787+05:30  INFO 19536 --- [reviewCollector] [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
2025-11-03T08:00:40.177+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
2025-11-03T08:00:40.208+05:30  INFO 19536 --- [reviewCollector] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2025-11-03T08:00:40.394+05:30  INFO 19536 --- [reviewCollector] [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection com.mysql.cj.jdbc.ConnectionImpl@408d945b
2025-11-03T08:00:40.397+05:30  INFO 19536 --- [reviewCollector] [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
2025-11-03T08:00:40.510+05:30  INFO 19536 --- [reviewCollector] [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
	Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-1)']
	Database driver: undefined/unknown
	Database version: 8.0.41
	Autocommit mode: undefined/unknown
	Isolation level: undefined/unknown
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2025-11-03T08:00:41.739+05:30  INFO 19536 --- [reviewCollector] [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2025-11-03T08:00:41.814+05:30  INFO 19536 --- [reviewCollector] [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2025-11-03T08:00:42.135+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.d.j.r.query.QueryEnhancerFactory     : Hibernate is in classpath; If applicable, HQL parser will be used.
2025-11-03T08:00:42.767+05:30  INFO 19536 --- [reviewCollector] [           main] c.R.r.service.CompanyAnalysisService     : No target company configured for startup run (analysis.target.company). Skipping initial analysis.
2025-11-03T08:00:43.073+05:30  WARN 19536 --- [reviewCollector] [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2025-11-03T08:00:43.644+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.impl.StdSchedulerFactory      : Using default implementation for ThreadExecutor
2025-11-03T08:00:43.656+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.core.SchedulerSignalerImpl    : Initialized Scheduler Signaller of type: class org.quartz.core.SchedulerSignalerImpl
2025-11-03T08:00:43.656+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.core.QuartzScheduler          : Quartz Scheduler v2.5.0 created.
2025-11-03T08:00:43.657+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.simpl.RAMJobStore             : RAMJobStore initialized.
2025-11-03T08:00:43.658+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.core.QuartzScheduler          : Scheduler meta-data: Quartz Scheduler (v2.5.0) 'quartzScheduler' with instanceId 'NON_CLUSTERED'
  Scheduler class: 'org.quartz.core.QuartzScheduler' - running locally.
  NOT STARTED.
  Currently in standby mode.
  Number of jobs executed: 0
  Using thread pool 'org.quartz.simpl.SimpleThreadPool' - with 10 threads.
  Using job-store 'org.quartz.simpl.RAMJobStore' - which does not support persistence. and is not clustered.

2025-11-03T08:00:43.658+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.impl.StdSchedulerFactory      : Quartz scheduler 'quartzScheduler' initialized from an externally provided properties instance.
2025-11-03T08:00:43.658+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.impl.StdSchedulerFactory      : Quartz scheduler version: 2.5.0
2025-11-03T08:00:43.658+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.core.QuartzScheduler          : JobFactory set to: org.springframework.scheduling.quartz.SpringBeanJobFactory@2004e611
2025-11-03T08:00:43.692+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
2025-11-03T08:00:43.867+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path '/'
2025-11-03T08:00:43.868+05:30  INFO 19536 --- [reviewCollector] [           main] o.s.s.quartz.SchedulerFactoryBean        : Starting Quartz Scheduler now
2025-11-03T08:00:43.869+05:30  INFO 19536 --- [reviewCollector] [           main] org.quartz.core.QuartzScheduler          : Scheduler quartzScheduler_$_NON_CLUSTERED started.
2025-11-03T08:00:43.885+05:30  INFO 19536 --- [reviewCollector] [           main] c.R.r.ReviewCollectorApplication         : Started ReviewCollectorApplication in 8.044 seconds (process running for 8.553)
2025-11-03T08:00:43.896+05:30  INFO 19536 --- [reviewCollector] [   scheduling-1] c.R.r.service.CompanyAnalysisService     : Starting scheduled analysis for one company: 
2025-11-03T08:00:43.897+05:30  WARN 19536 --- [reviewCollector] [   scheduling-1] c.R.r.service.CompanyAnalysisService     : No target company configured (analysis.target.company). Skipping scheduled analysis.
2025-11-03T08:00:43.901+05:30  INFO 19536 --- [reviewCollector] [   scheduling-1] c.R.r.service.ReviewProcessorService     : Running scheduled review processing...
2025-11-03T08:00:44.071+05:30  INFO 19536 --- [reviewCollector] [   scheduling-1] c.R.r.service.ReviewProcessorService     : Processing 1 pending reviews
2025-11-03T08:00:44.071+05:30  INFO 19536 --- [reviewCollector] [   scheduling-1] c.R.r.client.SentimentClient             : ? Calling Sentiment API: http://localhost:8000/predict with text: null
2025-11-03T08:00:44.155+05:30 ERROR 19536 --- [reviewCollector] [   scheduling-1] c.R.r.client.SentimentClient             : ? Failed to reach Sentiment API: 404 Not Found on POST request for "http://localhost:8000/predict": "{"detail":"Not Found"}"
2025-11-03T08:00:44.156+05:30 ERROR 19536 --- [reviewCollector] [   scheduling-1] c.R.r.service.ReviewProcessorService     : ? Failed to process review ID: 997 | Error: Failed to connect to Sentiment API at http://localhost:8000/predict
