package UI;

import domain.*;
import Service.*;
import repository.RepositoryException;
import util.paging.Page;
import validators.ValidationException;

import java.util.List;
import java.util.Scanner;

/**
 * Console menu of the application.
 */
public class Consola {
    private final Service service;
    private final Scanner scanner = new Scanner(System.in);
    private final int pageSize;
    /**
     * Creates the console over the service.
     *
     * @param service the application service
     */
    public Consola(Service service,int pageSize) {
        this.service = service;
        this.pageSize=pageSize;
    }

    private void afiseazaMeniu() {
        System.out.println();
        System.out.println("1. Adauga utilizator");
        System.out.println("2. Sterge utilizator");
        System.out.println("3. Adauga prietenie");
        System.out.println("4. Sterge prietenie");
        System.out.println("5. Afiseaza utilizatori");
        System.out.println("6. Afiseaza prietenii");
        System.out.println("7. Afiseaza numar comunitati");
        System.out.println("8. Afiseaza comunitate sociabila");
        System.out.println("9. Cauta utilizatori dupa prefixul prenumelui");
        System.out.println("10. Cauta utilizatori dupa nume");
        System.out.println("11. Cauta utilizatori dupa prefix si nume");
        System.out.println("12. Afiseaza utilizatorii cu nume lung");
        System.out.println("13. Afiseaza utilizatorii pe pagini");
        System.out.println("14. Afiseaza prietenii pe pagini");
        System.out.println("0. Iesire");
    }

    /**
     * Shows the menu until the user chooses to exit.
     * Errors are shown as messages.
     */
    public void run() {
        boolean activ = true;
        while (activ) {
            afiseazaMeniu();
            System.out.print("Optiune: ");
            String optiune = scanner.nextLine();
            try {
                switch (optiune) {
                    case "1": adaugaUtilizator();
                                break;
                    case "2": stergeUtilizator();
                                break;
                    case "3": adaugaPrietenie();
                                break;
                    case "4": stergePrietenie();
                                break;
                    case "5": afiseazaUtilizatori();
                                break;
                    case "6": afiseazaPrietenii();
                                break;
                    case "7": afiseazaNumarComunitati();
                                break;
                    case "8": afiseazaComunitateSociabila();
                                break;
                    case "9": cautaDupaPrenume();
                                break;
                    case "10": cautaDupaNume();
                                break;
                    case "11": cautaDupaPrenumeSiNume();
                                break;
                    case "12": afiseazaRezultate(service.cautaCuNumeLung());
                                break;
                    case "13": afiseazaUtilizatoriPagini();
                                break;
                    case "14": afiseazaPrieteniiPagini();
                                break;
                    case "0": activ = false;
                                break;
                    default : System.out.println("Optiune invalida");
                }
            } catch (ValidationException | ServiceException | RepositoryException | NumberFormatException | UnsupportedOperationException e) {
                System.out.println("Eroare: " + e.getMessage());
            }
        }
    }
    /**
     * Shows the users page by page; the user moves with n (next), p (previous) and q (quit).
     * Each page is requested again from the service, so the number of pages is always up to date.
     */
    private void afiseazaUtilizatoriPagini()
    {
        int pageNumber = 0;
        while (true) {
            Page<Utilizator> pagina = service.utilizatoriPePagina(pageNumber, pageSize);
            int total = pagina.getTotalNumberOfElements();
            if (total == 0) {
                System.out.println("Nu exista utilizatori");
                return;
            }
            int totalPagini = (total + pageSize - 1) / pageSize;
            if (pageNumber >= totalPagini) {   // dupa stergeri, pagina curenta a disparut
                pageNumber = totalPagini - 1;
                continue;
            }
            System.out.println("Pagina " + (pageNumber + 1) + " din " + totalPagini);
            pagina.getElementsOnPage().forEach(System.out::println);

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            String comanda = scanner.nextLine().trim().toLowerCase();
            switch (comanda) {
                case "n":
                    if (pageNumber + 1 < totalPagini) pageNumber++;
                    else System.out.println("Esti deja pe ultima pagina");
                    break;
                case "p":
                    if (pageNumber > 0) pageNumber--;
                    else System.out.println("Esti deja pe prima pagina");
                    break;
                case "q":
                    return;
                default:
                    System.out.println("Comanda necunoscuta");
            }
        }
    }
    /**
     * Shows the friends of a user page by page; the user moves with n (next), p (previous) and q (quit).
     * Each page is requested again from the service, so the number of pages is always up to date.
     */
    private void afiseazaPrieteniiPagini()
    {
        System.out.print("Id utilizator: ");
        int id = Integer.parseInt(scanner.nextLine());
        int pageNumber = 0;
        while (true) {
            Page<Utilizator> pagina = service.prieteniPePagina(id, pageNumber, pageSize);
            int total = pagina.getTotalNumberOfElements();
            if (total == 0) {
                System.out.println("Utilizatorul nu are prieteni");
                return;
            }
            int totalPagini = (total + pageSize - 1) / pageSize;
            if (pageNumber >= totalPagini) {   // dupa stergeri, pagina curenta a disparut
                pageNumber = totalPagini - 1;
                continue;
            }
            System.out.println("Pagina " + (pageNumber + 1) + " din " + totalPagini);
            pagina.getElementsOnPage().forEach(System.out::println);

            System.out.print("[n]ext, [p]revious, [q]uit: ");
            String comanda = scanner.nextLine().trim().toLowerCase();
            switch (comanda) {
                case "n":
                    if (pageNumber + 1 < totalPagini) pageNumber++;
                    else System.out.println("Esti deja pe ultima pagina");
                    break;
                case "p":
                    if (pageNumber > 0) pageNumber--;
                    else System.out.println("Esti deja pe prima pagina");
                    break;
                case "q":
                    return;
                default:
                    System.out.println("Comanda necunoscuta");
            }
        }
    }
    private void adaugaUtilizator() {
        System.out.print("Nume: ");
        String nume = scanner.nextLine();
        System.out.print("Prenume: ");
        String prenume = scanner.nextLine();
        int id =service.adaugaUtilizator(nume, prenume);
        System.out.println("Utilizator adaugat cu id-ul "+id);
    }

    private void stergeUtilizator() {
        System.out.print("Id utilizator: ");
        int id = Integer.parseInt(scanner.nextLine());
        service.stergeUtilizator(id);
        System.out.println("Utilizator sters");
    }

    private void adaugaPrietenie() {
        System.out.print("Id primul utilizator: ");
        int a = Integer.parseInt(scanner.nextLine());
        System.out.print("Id al doilea utilizator: ");
        int b = Integer.parseInt(scanner.nextLine());
        service.adaugaPrietenie(a, b);
        System.out.println("Prietenie adaugata");
    }

    private void stergePrietenie() {
        System.out.print("Id primul utilizator: ");
        int a = Integer.parseInt(scanner.nextLine());
        System.out.print("Id al doilea utilizator: ");
        int b = Integer.parseInt(scanner.nextLine());
        service.stergePrietenie(a, b);
        System.out.println("Prietenie stearsa");
    }

    private void afiseazaUtilizatori() {
        service.getUtilizatori().forEach(u -> System.out.println(u.getId() + ": " + u));
    }

    private void afiseazaPrietenii() {
        service.getPrietenii().forEach(System.out::println);
    }
    private void cautaDupaPrenume() {
        System.out.print("Prefixul prenumelui: ");
        String prefix = scanner.nextLine();
        afiseazaRezultate(service.cautaDupaPrenume(prefix));
    }

    private void cautaDupaNume() {
        System.out.print("Numele: ");
        String nume = scanner.nextLine();
        afiseazaRezultate(service.cautaDupaNume(nume));
    }

    private void cautaDupaPrenumeSiNume() {
        System.out.print("Prefixul prenumelui: ");
        String prefix = scanner.nextLine();
        System.out.print("Numele: ");
        String nume = scanner.nextLine();
        afiseazaRezultate(service.cautaDupaPrenumeSiNume(prefix, nume));
    }

    private void afiseazaRezultate(List<Utilizator> rezultate) {
        if (rezultate.isEmpty()) {
            System.out.println("Niciun utilizator gasit");
        } else {
            rezultate.forEach(u -> System.out.println(u.getId() + ": " + u));
        }
    }

    private void afiseazaNumarComunitati() {
        System.out.println("Numar comunitati: " + service.numarComunitati());
    }
    private void afiseazaComunitateSociabila() {
        service.comunitateSociabila().forEach(u -> System.out.println(u.getId() + ": " + u));
    }
}