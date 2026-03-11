package com.literalura.literalura.principal;

import com.literalura.literalura.dto.DatosAutor;
import com.literalura.literalura.dto.DatosLibro;
import com.literalura.literalura.dto.RespuestaGutendex;
import com.literalura.literalura.model.Autor;
import com.literalura.literalura.model.Libro;
import com.literalura.literalura.repository.AutorRepository;
import com.literalura.literalura.repository.LibroRepository;
import com.literalura.literalura.service.ConsumoAPI;
import com.literalura.literalura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private Scanner teclado = new Scanner(System.in);

    private ConsumoAPI consumoAPI = new ConsumoAPI();
    private ConvierteDatos convierteDatos = new ConvierteDatos();

    private final String URL_BASE = "https://gutendex.com/books/?search=";

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {

        var opcion = -1;

        while (opcion != 0) {

            var menu = """
                    
                    ----- LITERALURA -----
                    
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un año
                    5 - Listar libros por idioma
                    
                    0 - Salir
                    
                    """;

            System.out.println(menu);
            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Debes ingresar un número válido.");

                try {
                    Thread.sleep(3000); // pausa de 3 segundos
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }

                opcion = -1;
            }

            switch (opcion) {

                case 1:
                    buscarLibro();
                    break;

                case 2:
                    listarLibros();
                    break;

                case 3:
                    listarAutores();
                    break;

                case 4:
                    autoresVivos();
                    break;

                case 5:
                    librosPorIdioma();
                    break;

            }

        }

    }

    private void buscarLibro() {

        System.out.println("Escribe el nombre del libro:");
        var titulo = teclado.nextLine();

        var json = consumoAPI.obtenerDatos(URL_BASE + titulo.replace(" ", "%20"));
        var respuesta = convierteDatos.obtenerDatos(json, RespuestaGutendex.class);

        Optional<DatosLibro> libroBuscado = respuesta.resultados().stream().findFirst();

        if (libroBuscado.isPresent()) {

            DatosLibro datos = libroBuscado.get();

            if (libroRepository.existsByTitulo(datos.titulo())) {
                System.out.println("El libro ya está registrado.");
                return;
            }

            DatosAutor datosAutor = datos.autores().get(0);

            Autor autor = new Autor(
                    datosAutor.nombre(),
                    datosAutor.nacimiento(),
                    datosAutor.fallecimiento()
            );

            autorRepository.save(autor);

            Libro libro = new Libro(
                    datos.titulo(),
                    datos.idiomas().get(0),
                    datos.descargas(),
                    autor
            );

            libroRepository.save(libro);

            System.out.println("Libro guardado correctamente.");

        } else {

            System.out.println("Libro no encontrado.");

        }

    }

    private void listarLibros() {

        List<Libro> libros = libroRepository.findAll();

        libros.forEach(libro -> {
            System.out.println(
                    "Libro: " + libro.getTitulo() +
                            " | Autor: " + libro.getAutor().getNombre() +
                            " | Idioma: " + libro.getIdioma() +
                            " | Descargas: " + libro.getDescargas()
            );
        });

    }

    private void listarAutores() {

        List<Autor> autores = autorRepository.findAll();

        autores.forEach(autor -> {
            System.out.println(
                    "Autor: " + autor.getNombre() +
                            " | Nacimiento: " + autor.getNacimiento() +
                            " | Fallecimiento: " + autor.getFallecimiento()
            );
        });

    }

    private void autoresVivos() {

        System.out.println("Ingrese el año:");
        var ano = teclado.nextInt();

        List<Autor> autores = autorRepository
                .findByNacimientoLessThanEqualAndFallecimientoGreaterThanEqual(ano, ano);

        autores.forEach(a -> System.out.println(a.getNombre()));

    }

    private void librosPorIdioma() {

        System.out.println("""
                Idiomas disponibles:
                en - Inglés
                es - Español
                fr - Francés
                pt - Portugués
                """);

        var idioma = teclado.nextLine();

        List<Libro> libros = libroRepository.findByIdioma(idioma);

        libros.forEach(l -> System.out.println(l.getTitulo()));

    }

}