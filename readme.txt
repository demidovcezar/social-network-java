Toy Social Network - Laborator 7 (interfata grafica JavaFX)

1. Ce s-a schimbat
Consola este inlocuita cu o interfata grafica JavaFX. Repository-urile JDBC,
paginarea din laboratorul 6 si regulile din Service au ramas. In plus am adaugat
cererile de prietenie: o prietenie se salveaza doar daca destinatarul accepta.
Clasa Consola exista in continuare, dar nu mai este pornita de Main.

2. Configurare JavaFX
build.gradle.kts foloseste pluginul org.openjfx.javafxplugin cu modulele
javafx.controls si javafx.fxml. module-info.java cere JavaFX, java.sql si driverul
PostgreSQL si deschide pachetele pe care JavaFX le citeste prin reflexie:
domain catre javafx.base (PropertyValueFactory) si controller catre javafx.fxml
(campurile @FXML). Intr-un modul nu exista pachetul implicit, de aceea Main este
in pachetul app.

3. Arhitectura (MVC + Observer)
FXML (view) -> controller -> Service -> repository -> baza de date.
- StartApplication construieste repository-urile si Service-ul si le da
  controllerului prin setService. Controllerele nu contin SQL.
- Service implementeaza Observable (addObserver, removeObserver,
  notifyObservers), iar controllerele UtilizatorController si CereriController
  implementeaza Observer. Dupa fiecare modificare reusita Service apeleaza
  notifyObservers, iar controllerele isi reincarca tabelele. Din acest motiv nu
  trebuie sa reincarc manual tabelul dupa adaugare, stergere sau raspuns.
- Un controller se dezaboneaza cand fereastra lui se inchide (setOnHidden),
  altfel Service ar anunta o fereastra inchisa.

4. Cereri de prietenie
- StatusCerere: PENDING, APPROVED, REJECTED.
- CererePrietenie(id, from, to, status, date). Doar statusul se schimba.
- Tabela friend_requests (scriptul friend_requests.sql): id generat, from_id si
  to_id chei straine catre users cu ON DELETE CASCADE, status cu CHECK pe cele
  trei valori, CHECK (from_id <> to_id).
- CererePrietenieDbRepository implementeaza Repository<Long, CererePrietenie>
  cu JDBC. Statusul se scrie cu name() si se citeste cu valueOf.
  RepositoryFactory.createCerereRepository exista doar pentru DATABASE.
- Regulile din Service.trimiteCerere: utilizatorii exista; nu catre sine; nu
  catre un prieten existent; nu daca exista deja o cerere PENDING intre cei doi,
  in oricare sens (A-B sau B-A). Cererea porneste cu PENDING.
- Service.raspundeCerere: raspunsul este APPROVED sau REJECTED; doar destinatarul
  poate raspunde; o singura data (cererea trebuie sa fie PENDING). La APPROVED
  salvez intai prietenia si apoi schimb statusul, ca sa nu raman cu o cerere
  aprobata fara prietenie.

5. Ferestrele
- Fereastra principala: utilizatorii intr-un TableView, pe pagini, cu "Pagina x
  din y". Butoanele Modifica, Sterge si Prieteni / Cereri sunt active doar cu un
  utilizator selectat (disableProperty().bind).
- Formularul (acelasi pentru adaugare si modificare): primeste utilizatorul
  selectat sau null la adaugare. Stergerea cere confirmare.
- Fereastra Prieteni / Cereri: utilizatorul selectat este utilizatorul curent.
  Arata prietenii (paginat), cererile primite (id-ul expeditorului, data,
  statusul) si lista pentru trimitere. Accepta si Respinge sunt active doar
  pentru o cerere PENDING. Fereastra nu e modala, deci pot deschide doua odata.
- Utilizator.equals() compara doar id-ul, deci dupa o modificare TableView nu
  redesena randul; de aceea apelez refresh() dupa setItems.

6. Exceptii
Controllerele prind ValidationException, ServiceException, RepositoryException
si IllegalArgumentException (cu multi-catch) si afiseaza mesajul lor specific
intr-un Alert, fara stack trace. Nu exista catch (Exception e) si nu exista catch
gol. Dupa o eroare in formular, formularul ramane deschis ca sa pot corecta.

7. Demonstratie
1. Selectez utilizatorul A, Prieteni / Cereri, si trimit o cerere catre B.
2. Deschid fereastra lui B: cererea apare cu PENDING. O accept: statusul devine
   APPROVED, iar prietenia apare la A si la B in ambele ferestre.
3. Trimit o cerere A catre C si o resping: REJECTED.
4. Trimit din nou o cerere unde exista deja una PENDING sau sunt deja prieteni:
   primesc un mesaj de refuz.
5. In pgAdmin: SELECT * FROM friend_requests; arata statusurile.
