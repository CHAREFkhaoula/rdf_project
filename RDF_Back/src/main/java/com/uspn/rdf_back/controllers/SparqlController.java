package com.uspn.rdf_back.controllers;

import com.uspn.rdf_back.core.ProjectContext;
import com.uspn.rdf_back.services.SparqlService;
import org.eclipse.rdf4j.query.TupleQuery;
import org.eclipse.rdf4j.repository.RepositoryConnection;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sparql")
public class SparqlController {

    @GetMapping("/entity")
    public List<Map<String, String>> inspectEntity(@RequestParam("iri") String iri) {

        List<Map<String, String>> out = new ArrayList<>();

        try (RepositoryConnection conn = ProjectContext.getRepository().getConnection()) {

            String query = """
                SELECT ?p ?o
                WHERE {
                  <%s> ?p ?o
                }
            """.formatted(iri);

            TupleQuery tq = conn.prepareTupleQuery(query);
            try (var res = tq.evaluate()) {
                while (res.hasNext()) {
                    var b = res.next();
                    out.add(Map.of(
                            "predicate", b.getValue("p").stringValue(),
                            "object", b.getValue("o").stringValue()
                    ));
                }
            }
        }

        return out;
    }
}

