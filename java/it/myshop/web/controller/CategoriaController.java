
package it.myshop.web.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import it.myshop.web.model.Categoria;
import it.myshop.web.repository.CategoriaRepository;

@Controller // Indica a Spring che questa classe è un Controller
@RequestMapping("/categoria") // Tutti gli URL di questa classe iniziano con /categoria
public class CategoriaController {

    @Autowired
    private CategoriaRepository repository; // Spring inietta automaticamente il Repository

    @ResponseBody // Restituisce il risultato direttamente nel corpo della risposta HTTP
    @GetMapping("/add") // Metodo richiamabile tramite GET all'indirizzo /categoria/add
    public String add() {

        Categoria c = new Categoria(); // Creo un nuovo oggetto Categoria
        c.setNome("E-BOOK"); // Imposto il nome
        c.setDescrizione("Libri digitali!"); // Imposto la descrizione

        repository.save(c); // Salva automaticamente la categoria nel database
                             // Non devo scrivere manualmente una query SQL

        return "test inserimento!";
    }

    @ResponseBody
    @GetMapping("/") // URL: /categoria/
    public String get() {

        Iterable<Categoria> categorie = repository.findAll();
        // findAll() recupera tutte le categorie presenti nel database
        // Restituisce un Iterable, cioè una collezione di elementi iterabili

        categorie.forEach((Categoria c) -> {
            // Scorro tutte le categorie recuperate

            System.out.println(c.getId() + " - " + c.getNome());
            // Stampo ID e nome di ogni categoria nella console
        });

        return "test get!";
    }

    @ResponseBody
    @GetMapping("/getById") // URL: /categoria/getById
    public String getById() {

        Optional<Categoria> categoria = repository.findById(2);
        // Cerca una categoria tramite ID
        // Optional indica che il risultato potrebbe non esistere

        return categoria.get().getNome();
        // get() recupera l'oggetto contenuto nell'Optional
        // getNome() restituisce il nome della categoria
        // ATTENZIONE: se l'ID non esiste, get() genera un'eccezione
    }

    @ResponseBody
    @GetMapping("/getByNome") // URL: /categoria/getByNome
    public String getByNome() {

        Categoria c1 = repository.findByNome("TV");
        // Spring Data JPA genera automaticamente una query
        // SELECT c FROM Categoria c WHERE nome = ?

        Categoria c2 = repository.findCategoriaByNome("E-BOOK");
        // Anche questo metodo viene interpretato da Spring Data JPA
        // Cerca una categoria in base al nome

        System.out.println(c1.getNome() + "-" + c2.getNome());
        // Stampo i nomi delle due categorie nella console

        return "";
    }

    @ResponseBody
    @GetMapping("/getByNomeLike") // URL: /categoria/getByNomeLike
    public String getByNomeLike() {

        List<Categoria> c1 = repository.getByNomeLike("ELETTRO%");
        // Cerca tutte le categorie il cui nome corrisponde al pattern indicato
        // SELECT c FROM Categoria c WHERE nome LIKE ?
        // Il simbolo % indica che possono esserci altri caratteri dopo ELETTRO

        System.out.println(c1.size());
        // Restituisce il numero di categorie trovate

        return "";
    }
}
