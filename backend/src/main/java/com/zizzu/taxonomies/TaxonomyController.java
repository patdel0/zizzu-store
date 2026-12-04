package com.zizzu.taxonomies;

import com.zizzu.taxonomies.dto.TaxonomyRequest;
import com.zizzu.taxonomies.dto.TaxonomyResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** REST endpoints for creating, reading, updating and deleting taxonomies. */
@Controller
@CrossOrigin(origins = "${app.cors.origins}")
@RequestMapping(path = "/taxonomies")
public class TaxonomyController {
  @Autowired private TaxonomyRepository taxonomyRepository;

  /** Creates a taxonomy and returns it with its location in the {@code Location} header. */
  @PostMapping
  public @ResponseBody ResponseEntity<TaxonomyResponse> addNewTaxonomy(
      @Valid @RequestBody TaxonomyRequest taxonomyRequest) {
    Taxonomy t = new Taxonomy();
    t.setName(taxonomyRequest.name());

    Taxonomy saved;
    try {
      saved = taxonomyRepository.save(t);
    } catch (DataIntegrityViolationException e) {
      System.out.println(e);
      return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(saved.getId())
            .toUri();
    return ResponseEntity.created(location).body(TaxonomyResponse.from(saved));
  }

  /** Updates the taxonomy with the given ID, or returns 404 if it does not exist. */
  @PutMapping(path = "/{id}")
  public @ResponseBody ResponseEntity<TaxonomyResponse> updateTaxonomy(
      @PathVariable Integer id, @Valid @RequestBody TaxonomyRequest taxonomyRequest) {
    Taxonomy foundTaxonomy = taxonomyRepository.findById(id).orElse(null);
    if (foundTaxonomy == null) {
      return ResponseEntity.notFound().build();
    }

    try {
      foundTaxonomy.setName(taxonomyRequest.name());
      Taxonomy saved = taxonomyRepository.save(foundTaxonomy);
      return ResponseEntity.ok(TaxonomyResponse.from(saved));
    } catch (DataIntegrityViolationException e) {
      return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
  }

  /** Deletes the taxonomy with the given ID and returns a status message. */
  @DeleteMapping(path = "/{id}")
  public @ResponseBody String deleteTaxonomy(@PathVariable Integer id) {
    if (!taxonomyRepository.existsById(id)) {
      return "Taxonomy not found.";
    }
    taxonomyRepository.deleteById(id);
    return "Taxonomy deleted.";
  }

  /** Returns the taxonomy with the given ID, or 404 if it does not exist. */
  @GetMapping(path = "/{id}")
  public @ResponseBody ResponseEntity<TaxonomyResponse> getTaxonomy(@PathVariable Integer id) {
    Optional<Taxonomy> existing = taxonomyRepository.findById(id);
    return existing
        .map(taxonomy -> ResponseEntity.ok(TaxonomyResponse.from(taxonomy)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  /** Returns one page of taxonomies, using zero-based page numbers. */
  @GetMapping
  public @ResponseBody Iterable<TaxonomyResponse> getAllTaxonomies(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "30") int size,
      @RequestParam(required = false) String name) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Taxonomy> results = taxonomyRepository.findAll(pageable);

    if (name != null) {
      pageable = PageRequest.of(page, size, Sort.by("name"));
      results = taxonomyRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    return results.stream().map(TaxonomyResponse::from).toList();
  }
}
