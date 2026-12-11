package co.edu.sena.agi.api;

import co.edu.sena.agi.dto.CategoriaDto;
import co.edu.sena.agi.dto.CategoriaFormulario;
import co.edu.sena.agi.seguridad.RequiereAdministrador;
import co.edu.sena.agi.servicio.CategoriaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Servicio web de categorías.
 * <ul>
 *   <li>GET    /api/categorias       : lista de categorías (público; botones de filtro).</li>
 *   <li>GET    /api/categorias/{id}  : una categoría (público).</li>
 *   <li>POST   /api/categorias       : crea una categoría (administrador).</li>
 *   <li>PUT    /api/categorias/{id}  : cambia el nombre (administrador).</li>
 *   <li>DELETE /api/categorias/{id}  : elimina una categoría sin guías (administrador).</li>
 * </ul>
 *
 * @author Andrea Nathaly Rey Castiblanco
 * @version 6.0
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaApiController {

    private final CategoriaService categoriaService;

    /**
     * @param categoriaService servicio de categorías
     */
    public CategoriaApiController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * @return categorías en orden alfabético
     */
    @GetMapping
    public List<CategoriaDto> listarCategorias() {
        return categoriaService.listarCategoriasParaApi();
    }

    /**
     * @param idCategoria id de la categoría
     * @return la categoría, o 404 si no existe
     */
    @GetMapping("/{idCategoria}")
    public CategoriaDto obtenerCategoria(@PathVariable("idCategoria") Integer idCategoria) {
        return categoriaService.obtenerCategoriaParaApi(idCategoria);
    }

    /**
     * Crea una categoría. Si los datos no son válidos, {@code @Valid} detiene la petición y
     * ManejadorErroresApi responde 400 con el error del campo.
     *
     * @param formulario nombre de la categoría en JSON
     * @return 201 con la categoría y el encabezado Location, o 409 si el nombre ya existe
     */
    @PostMapping
    @RequiereAdministrador
    public ResponseEntity<CategoriaDto> crearCategoria(@Valid @RequestBody CategoriaFormulario formulario) {
        CategoriaDto categoria = categoriaService.registrarCategoria(formulario);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{idCategoria}").buildAndExpand(categoria.idCategoria()).toUri();
        return ResponseEntity.created(ubicacion).body(categoria);
    }

    /**
     * @param idCategoria id de la categoría
     * @param formulario  nombre nuevo en JSON
     * @return 200 con la categoría actualizada, 400, 404 o 409
     */
    @PutMapping("/{idCategoria}")
    @RequiereAdministrador
    public CategoriaDto actualizarCategoria(@PathVariable("idCategoria") Integer idCategoria,
                                            @Valid @RequestBody CategoriaFormulario formulario) {
        return categoriaService.actualizarCategoria(idCategoria, formulario);
    }

    /**
     * @param idCategoria id de la categoría
     * @return 204 sin contenido, 404 si no existe o 409 si todavía tiene guías
     */
    @DeleteMapping("/{idCategoria}")
    @RequiereAdministrador
    public ResponseEntity<Void> eliminarCategoria(@PathVariable("idCategoria") Integer idCategoria) {
        categoriaService.eliminarCategoria(idCategoria);
        return ResponseEntity.noContent().build();
    }
}
