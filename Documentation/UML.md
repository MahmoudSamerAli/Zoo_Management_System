```mermaid
classDiagram
    %% ==============================
    %% ENUMS
    %% ==============================
    class Gender {
      <<enumeration>>
      MALE
      FEMALE
    }
    class HabitatType {
      <<enumeration>>
      SAVANNAH
      FOREST
      DESERT
      AQUATIC
      MOUNTAIN
      GRASSLAND
      POLAR
      RAINFOREST
    }
    class HealthStatus {
      <<enumeration>>
      HEALTHY("Healthy")
      INJURED("Injured")
      SICK("Sick")
      RECOVERING("Recovering")
      CRITICAL("Critical")
      VACCINATED("Vaccinated")
      +toString() String
      +fromDisplayName(String) HealthStatus
    }
    class TicketType {
      <<enumeration>>
      ADULT
      CHILD
      SENIOR
      STUDENT
      FORIGNER
    }
    class EmployeeRole {
      <<enumeration>>
      ZOOKEEPER
      VETERINARIAN
      CURATOR
      DIRECTOR
      SECURITY
      MAINTENANCE
      ADMINISTRATOR
    }
    class IncomeType {
      <<enumeration>>
      GIFT_SHOP
      KIOSK
      FOOD_COURT
      DONATION
      OTHER
    }
    class Region {
      <<enumeration>>
      AFRICA
      ASIA
      AUSTRALIA
      EUROPE
      NORTH_AMERICA
      SOUTH_AMERICA
      ANTARCTICA
    }
    class ConservationStatus {
      <<enumeration>>
      LEAST_CONCERN
      NEAR_THREATENED
      VULNERABLE
      ENDANGERED
      CRITICALLY_ENDANGERED
      EXTINCT_IN_WILD
    }
    class Diet {
      <<enumeration>>
      CARNIVOROUS
      HERBIVOROUS
      OMNIVOROUS
    }
    class AnimalType {
      <<enumeration>>
      MAMMAL
      BIRD
      REPTILE
      AMPHIBIAN
      FISH
      INVERTEBRATE
    }

    %% ==============================
    %% DOMAIN MODELS
    %% ==============================
    class Animal {
        -String id
        -String name
        -Species species
        -Gender gender
        -LocalDate birthDate
        -String enclosureId
        -double weightKg
        -HealthStatus healthStatus
        +getId() String
        +getName() String
        +getSpecies() Species
        +getGender() Gender
        +getBirthDate() LocalDate
        +getEnclosureId() String
        +getWeightKg() double
        +getHealthStatus() HealthStatus
        +setName(String)
        +setSpecies(Species)
        +setGender(Gender)
        +setBirthDate(LocalDate)
        +setEnclosureId(String)
        +setWeightKg(double)
        +setHealthStatus(HealthStatus)
        +fromCsv(String,Map) Animal
        +toCsv() String
    }
    class Species {
        -String id
        -String commonName
        -String scientificName
        -AnimalType animalType
        -Region nativeRegion
        -HabitatType preferredHabitat
        -Diet diet
        -ConservationStatus conservationStatus
        +getId() String
        +getCommonName() String
        +getScientificName() String
        +getAnimalType() AnimalType
        +getNativeRegion() Region
        +getPreferredHabitat() HabitatType
        +getDiet() Diet
        +getConservationStatus() ConservationStatus
        +setCommonName(String)
        +setScientificName(String)
        +setAnimalType(AnimalType)
        +setNativeRegion(Region)
        +setPreferredHabitat(HabitatType)
        +setDiet(Diet)
        +setConservationStatus(ConservationStatus)
        +fromCsv(String) Species
        +toCsv() String
        +toString() String
    }
    class Employee {
        -String id
        -String firstName
        -String lastName
        -EmployeeRole role
        -String department
        -LocalDate hireDate
        -double salary
        -String phoneNumber
        -String email
        +getId() String
        +getFirstName() String
        +getLastName() String
        +getRole() EmployeeRole
        +getDepartment() String
        +getHireDate() LocalDate
        +getSalary() double
        +getPhoneNumber() String
        +getEmail() String
        +setFirstName(String)
        +setLastName(String)
        +setRole(EmployeeRole)
        +setDepartment(String)
        +setHireDate(LocalDate)
        +setSalary(double)
        +setPhoneNumber(String)
        +setEmail(String)
        +fromCsv(String) Employee
        +toCsv() String
    }
    class Enclosure {
        -String id
        -String name
        -HabitatType habitatType
        -double areaSquareMeters
        -int capacity
        -String locationNotes
        +getId() String
        +getName() String
        +getHabitatType() HabitatType
        +getAreaSquareMeters() double
        +getCapacity() int
        +getLocationNotes() String
        +setName(String)
        +setHabitatType(HabitatType)
        +setAreaSquareMeters(double)
        +setCapacity(int)
        +setLocationNotes(String)
        +fromCsv(String) Enclosure
        +toCsv() String
        +toString() String
    }
    class Visitor {
        -String id
        -String fullName
        -TicketType ticketType
        -LocalDate visitDate
        -double ticketPrice
        +getId() String
        +getFullName() String
        +getTicketType() TicketType
        +getVisitDate() LocalDate
        +getTicketPrice() double
        +setFullName(String)
        +setTicketType(TicketType)
        +setVisitDate(LocalDate)
        +fromCsv(String) Visitor
        +toCsv() String
    }
    class Income {
        -String id
        -LocalDate date
        -IncomeType type
        -String description
        -double amount
        +getId() String
        +getDate() LocalDate
        +getType() IncomeType
        +getDescription() String
        +getAmount() double
        +setDate(LocalDate)
        +setType(IncomeType)
        +setDescription(String)
        +setAmount(double)
        +fromCsv(String) Income
        +toCsv() String
    }
    class Report {
        -List~String~ headers
        -List~List~ rows
        +saveToCsv(String filePath) void
    }

    Animal --> Species : has
    Animal --> Gender : uses
    Animal --> HealthStatus : uses
    Animal --> Enclosure : lives in
    Species --> AnimalType : uses
    Species --> Region : uses
    Species --> HabitatType : uses
    Species --> Diet : uses
    Species --> ConservationStatus : uses
    Employee --> EmployeeRole : uses
    Enclosure --> HabitatType : uses
    Visitor --> TicketType : uses
    Income --> IncomeType : uses

    %% ==============================
    %% STRATEGY
    %% ==============================
    class PricingService {
        -PricingService instance
        -TicketPriceStrategy strategy
        +getInstance() PricingService
        +setStrategy(TicketPriceStrategy)
        +calculatePrice(TicketType,LocalDate) double
    }
    class TicketPriceStrategy {
        <<interface>>
        +calculatePrice(TicketType, LocalDate) double
    }
    class StandardPricing {
        +calculatePrice(TicketType, LocalDate) double
    }
    class WeekdayDiscountPricing {
        +calculatePrice(TicketType, LocalDate) double
    }
    Visitor --> PricingService : uses
    PricingService --> TicketPriceStrategy : holds
    TicketPriceStrategy <|.. StandardPricing
    TicketPriceStrategy <|.. WeekdayDiscountPricing

    %% ==============================
    %% BUILDER
    %% ==============================
    class AnimalBuilder {
        -String id
        -String name
        -Species species
        -Gender gender
        -LocalDate birthDate
        -String enclosureId
        -double weightKg
        -HealthStatus healthStatus
        +id(String) AnimalBuilder
        +name(String) AnimalBuilder
        +species(Species) AnimalBuilder
        +gender(Gender) AnimalBuilder
        +birthDate(LocalDate) AnimalBuilder
        +enclosureId(String) AnimalBuilder
        +weightKg(double) AnimalBuilder
        +healthStatus(HealthStatus) AnimalBuilder
        +build() Animal
    }

    %% ==============================
    %% PERSISTENCE
    %% ==============================
    class DatabaseManager {
        -DatabaseManager instance
        -SQLDatabaseStrategy sqlStrategy
        -FileDatabaseStrategy fileStrategy
        -boolean sqlAvailable
        +getInstance() DatabaseManager
        +isSqlAvailable() boolean
        +syncFileToSql()
        -backupFileData()
    }
    class SQLDatabaseStrategy {
        -String url
        -String user
        -String password
        -Connection connection
        +connect()
        +disconnect()
        +isAvailable() boolean
        +getConnection() Connection
        -createTablesIfNeeded()
    }
    class FileDatabaseStrategy {
        -Path baseDir
        +connect()
        +disconnect()
        +isAvailable() boolean
        +saveLines(entityName, lines)
        +loadLines(entityName) List
    }
    DatabaseManager --> SQLDatabaseStrategy : uses
    DatabaseManager --> FileDatabaseStrategy : uses

    class AnimalDataAccess {
        +loadAll() List~Animal~
        +saveAll(List~Animal~)
        +loadFromSql() List~Animal~
        +saveToSql(List~Animal~)
        +saveToSql(List~Animal~, Connection)
        +loadFromFile() List~Animal~
        +saveToFile(List~Animal~)
    }
    class EmployeeDataAccess {
        +loadAll() List~Employee~
        +saveAll(List~Employee~)
        +loadFromSql() List~Employee~
        +saveToSql(List~Employee~)
        +saveToSql(List~Employee~, Connection)
        +loadFromFile() List~Employee~
        +saveToFile(List~Employee~)
    }
    class EnclosureDataAccess {
        +loadAll() List~Enclosure~
        +saveAll(List~Enclosure~)
        +loadFromSql() List~Enclosure~
        +saveToSql(List~Enclosure~)
        +saveToSql(List~Enclosure~, Connection)
        +loadFromFile() List~Enclosure~
        +saveToFile(List~Enclosure~)
    }
    class IncomeDataAccess {
        +loadAll() List~Income~
        +saveAll(List~Income~)
        +loadFromSql() List~Income~
        +saveToSql(List~Income~)
        +saveToSql(List~Income~, Connection)
        +loadFromFile() List~Income~
        +saveToFile(List~Income~)
    }
    class SpeciesDataAccess {
        +loadAll() List~Species~
        +saveAll(List~Species~)
        +loadFromSql() List~Species~
        +saveToSql(List~Species~)
        +saveToSql(List~Species~, Connection)
        +loadFromFile() List~Species~
        +saveToFile(List~Species~)
    }
    class VisitorDataAccess {
        +loadAll() List~Visitor~
        +saveAll(List~Visitor~)
        +loadFromSql() List~Visitor~
        +saveToSql(List~Visitor~)
        +saveToSql(List~Visitor~, Connection)
        +loadFromFile() List~Visitor~
        +saveToFile(List~Visitor~)
    }

    AnimalService ..> AnimalDataAccess : uses
    EmployeeService ..> EmployeeDataAccess : uses
    EnclosureService ..> EnclosureDataAccess : uses
    IncomeService ..> IncomeDataAccess : uses
    SpeciesService ..> SpeciesDataAccess : uses
    VisitorService ..> VisitorDataAccess : uses

    %% ==============================
    %% OBSERVER
    %% ==============================
    class ZooObservable {
        <<abstract>>
        -List~ZooObserver~ observers
        +addObserver(ZooObserver)
        +removeObserver(ZooObserver)
        #notifyObservers(Object)
    }
    class ZooObserver {
        <<interface>>
        +update(ZooObservable, Object)
    }

    %% ==============================
    %% SERVICES
    %% ==============================
    class AnimalService {
        -AnimalService instance
        -ZooAbstractFactory factory
        +getInstance() AnimalService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllAnimals() List~Animal~
        +getAnimalEnumeration() Enumeration~Animal~
        +addAnimal(Animal)
        +updateAnimal(Animal)
        +deleteAnimal(String)
    }
    class EmployeeService {
        -EmployeeService instance
        -ZooAbstractFactory factory
        +getInstance() EmployeeService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllEmployees() List~Employee~
        +getEmployeeEnumeration() Enumeration~Employee~
        +addEmployee(Employee)
        +updateEmployee(Employee)
        +deleteEmployee(String)
    }
    class EnclosureService {
        -EnclosureService instance
        -ZooAbstractFactory factory
        +getInstance() EnclosureService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllEnclosures() List~Enclosure~
        +getEnclosureEnumeration() Enumeration~Enclosure~
        +addEnclosure(Enclosure)
        +updateEnclosure(Enclosure)
        +deleteEnclosure(String)
    }
    class IncomeService {
        -IncomeService instance
        -ZooAbstractFactory factory
        +getInstance() IncomeService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllIncomes() List~Income~
        +getIncomeEnumeration() Enumeration~Income~
        +addIncome(Income)
        +updateIncome(Income)
        +deleteIncome(String)
    }
    class SpeciesService {
        -SpeciesService instance
        -ZooAbstractFactory factory
        +getInstance() SpeciesService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllSpecies() List~Species~
        +getSpeciesEnumeration() Enumeration~Species~
        +addSpecies(Species)
        +updateSpecies(Species)
        +deleteSpecies(String)
    }
    class VisitorService {
        -VisitorService instance
        -ZooAbstractFactory factory
        +getInstance() VisitorService
        +getFactory() ZooAbstractFactory
        +setFactory(ZooAbstractFactory)
        +getAllVisitors() List~Visitor~
        +getVisitorEnumeration() Enumeration~Visitor~
        +addVisitor(Visitor)
        +updateVisitor(Visitor)
        +deleteVisitor(String)
    }

    ZooObservable <|-- AnimalService : Subject
    ZooObservable <|-- EmployeeService
    ZooObservable <|-- EnclosureService
    ZooObservable <|-- IncomeService
    ZooObservable <|-- SpeciesService
    ZooObservable <|-- VisitorService

    %% ==============================
    %% ABSTRACT FACTORY
    %% ==============================
    class ZooAbstractFactory {
        <<interface>>
        +createSpecies(String,String,AnimalType,Region,HabitatType,Diet,ConservationStatus) Species
        +createAnimal(String,Species,Gender,LocalDate,String,double,HealthStatus) Animal
        +createEnclosure(String,HabitatType,double,int,String) Enclosure
        +createEmployee(String,String,EmployeeRole,String,LocalDate,double,String,String) Employee
        +createVisitor(String,TicketType,LocalDate) Visitor
        +createIncome(LocalDate,IncomeType,String,double) Income
    }
    class DefaultZooFactory {
        -DefaultZooFactory instance
        -IdGenerator idGenerator
        +getInstance() DefaultZooFactory
        +createSpecies(...) Species
        +createAnimal(...) Animal
        +createEnclosure(...) Enclosure
        +createEmployee(...) Employee
        +createVisitor(...) Visitor
        +createIncome(...) Income
    }
    class SecureZooFactory {
        -SecureZooFactory instance
        +getInstance() SecureZooFactory
        +createSpecies(...) Species
        +createAnimal(...) Animal
        +createEnclosure(...) Enclosure
        +createEmployee(...) Employee
        +createVisitor(...) Visitor
        +createIncome(...) Income
    }
    ZooAbstractFactory <|.. DefaultZooFactory
    ZooAbstractFactory <|.. SecureZooFactory

    AnimalService --> ZooAbstractFactory : holds
    EmployeeService --> ZooAbstractFactory
    EnclosureService --> ZooAbstractFactory
    IncomeService --> ZooAbstractFactory
    SpeciesService --> ZooAbstractFactory
    VisitorService --> ZooAbstractFactory

    %% ==============================
    %% FACTORY METHOD (Report)
    %% ==============================
    class ReportGenerator {
        <<abstract>>
        #generateReport() Report
        +exportToCSV(String)
    }
    class AnimalReportGenerator {
        +generateReport() Report
    }
    class FinancialReportGenerator {
        +generateReport() Report
    }
    ReportGenerator <|-- AnimalReportGenerator
    ReportGenerator <|-- FinancialReportGenerator
    ReportGenerator --> Report : creates

    %% ==============================
    %% COMMAND
    %% ==============================
    class Command {
        <<interface>>
        +execute()
        +undo()
    }
    class FunctionalCommand {
        -Runnable executeAction
        -Runnable undoAction
        +execute()
        +undo()
    }
    class CommandInvoker {
        -Stack~Command~ history
        +executeCommand(Command)
        +undoLast()
    }
    Command <|.. FunctionalCommand
    CommandInvoker --> Command

    %% ==============================
    %% DECORATOR (ID Generator)
    %% ==============================
    class IdGenerator {
        <<interface>>
        +generate(entityType String) String
    }
    class UuidGenerator {
        +generate(entityType String) String
    }
    class FormattedIdGeneratorDecorator {
        -IdGenerator wrappedGenerator
        -Map~String,Integer~ counters
        -Map~String,String~ prefixes
        +generate(entityType String) String
        -initPrefixes()
        -initializeCounters()
        -findNextNumber(entityType String) int
        -loadEntities(String) List
        -getId(Object) String
    }
    IdGenerator <|.. UuidGenerator
    IdGenerator <|.. FormattedIdGeneratorDecorator
    FormattedIdGeneratorDecorator --> IdGenerator : wraps
    DefaultZooFactory --> FormattedIdGeneratorDecorator : uses

    %% ==============================
    %% UTILITY
    %% ==============================
    class Logger {
        -Logger instance
        -PrintWriter writer
        +getInstance() Logger
        +info(String)
    }
    class DataMerger {
        +merge(List~T~, List~T~, Function~T,String~) List~T~
    }
    class ZooFactory {
        -ZooAbstractFactory factory
        +setFactory(ZooAbstractFactory)
        +getInstance() ZooAbstractFactory
    }

    Logger ..> DatabaseManager : logs
    Logger ..> IncomeService : logs
    DataMerger ..> DatabaseManager : used in sync
    ZooFactory ..> DefaultZooFactory : provides factory

    %% ==============================
    %% UI LAYER
    %% ==============================
    class MainFrame {
        +MainFrame()
        -createTabPanel(JPanel) JPanel
        -createFrameIcon() Image
    }
    class HeaderPanel {
        +HeaderPanel()
        +createPawPrintIcon(int) Image
    }
    class GradientPanel {
        -Color color1
        -Color color2
        +paintComponent(Graphics)
    }
    class ZooTheme {
        +Color PRIMARY_DEEP_GREEN$
        +Color PRIMARY_LEAF_GREEN$
        +Color ACCENT_GOLD$
        +Color BACKGROUND_LIGHT$
        +Font HEADER_FONT$
        +Font BODY_FONT$
        +createStyledButton(String) JButton$
        +styleTable(JTable)$
        +createPawPrintIcon(int) ImageIcon$
    }
    MainFrame --> HeaderPanel
    MainFrame --> GradientPanel
    HeaderPanel --> ZooTheme : uses

    class AnimalPanel {
        -AnimalService service
        -CommandInvoker invoker
        +AnimalPanel()
        +update(ZooObservable, Object)
    }
    class EmployeePanel {
        -EmployeeService service
        -CommandInvoker invoker
        +EmployeePanel()
        +update(ZooObservable, Object)
    }
    class EnclosurePanel {
        -EnclosureService service
        -CommandInvoker invoker
        +EnclosurePanel()
        +update(ZooObservable, Object)
    }
    class IncomePanel {
        -IncomeService service
        -CommandInvoker invoker
        +IncomePanel()
        +update(ZooObservable, Object)
    }
    class SpeciesPanel {
        -SpeciesService service
        -CommandInvoker invoker
        +SpeciesPanel()
        +update(ZooObservable, Object)
    }
    class VisitorPanel {
        -VisitorService service
        -CommandInvoker invoker
        +VisitorPanel()
        +update(ZooObservable, Object)
    }
    class ReportingPanel {
        +ReportingPanel()
        +update(ZooObservable, Object)
    }
    class AnimalReportPanel {
        +AnimalReportPanel()
        +update(ZooObservable, Object)
    }

    ZooObserver <|.. AnimalPanel : implements
    ZooObserver <|.. EmployeePanel
    ZooObserver <|.. EnclosurePanel
    ZooObserver <|.. IncomePanel
    ZooObserver <|.. SpeciesPanel
    ZooObserver <|.. VisitorPanel
    ZooObserver <|.. ReportingPanel
    ZooObserver <|.. AnimalReportPanel

    MainFrame --> AnimalPanel
    MainFrame --> EmployeePanel
    MainFrame --> EnclosurePanel
    MainFrame --> IncomePanel
    MainFrame --> SpeciesPanel
    MainFrame --> VisitorPanel
    MainFrame --> ReportingPanel
    MainFrame --> AnimalReportPanel

    class AddEditAnimalDialog {
        -Animal animal
        -Animal createdAnimal
        +AddEditAnimalDialog(Animal)
        +getCreatedAnimal() Animal
    }
    class AddEditEmployeeDialog {
        -Employee employee
        -Employee createdEmployee
        +AddEditEmployeeDialog(Employee)
        +getCreatedEmployee() Employee
    }
    class AddEditEnclosureDialog {
        -Enclosure enclosure
        -Enclosure createdEnclosure
        +AddEditEnclosureDialog(Enclosure)
        +getCreatedEnclosure() Enclosure
    }
    class AddEditIncomeDialog {
        -Income income
        -Income createdIncome
        +AddEditIncomeDialog(Income)
        +getCreatedIncome() Income
    }
    class AddEditSpeciesDialog {
        -Species species
        -Species createdSpecies
        +AddEditSpeciesDialog(Species)
        +getCreatedSpecies() Species
    }
    class AddEditVisitorDialog {
        -Visitor visitor
        -Visitor createdVisitor
        +AddEditVisitorDialog(Visitor)
        +getCreatedVisitor() Visitor
    }

    AnimalPanel ..> AddEditAnimalDialog : creates
    EmployeePanel ..> AddEditEmployeeDialog : creates
    EnclosurePanel ..> AddEditEnclosureDialog : creates
    IncomePanel ..> AddEditIncomeDialog : creates
    SpeciesPanel ..> AddEditSpeciesDialog : creates
    VisitorPanel ..> AddEditVisitorDialog : creates

    %% Observer registrations
    AnimalPanel ..> AnimalService : observes
    EmployeePanel ..> EmployeeService : observes
    EnclosurePanel ..> EnclosureService : observes
    IncomePanel ..> IncomeService : observes
    SpeciesPanel ..> SpeciesService : observes
    VisitorPanel ..> VisitorService : observes
    ReportingPanel ..> VisitorService : observes
    ReportingPanel ..> IncomeService : observes
    AnimalReportPanel ..> AnimalService : observes
    AnimalReportPanel ..> SpeciesService : observes
    AnimalReportPanel ..> EnclosureService : observes

    %% Panels use Command invoker
    AnimalPanel --> CommandInvoker : uses
    EmployeePanel --> CommandInvoker : uses
    EnclosurePanel --> CommandInvoker : uses
    IncomePanel --> CommandInvoker : uses
    SpeciesPanel --> CommandInvoker : uses
    VisitorPanel --> CommandInvoker : uses

    %% Factory uses Builder
    DefaultZooFactory --> AnimalBuilder : uses
```