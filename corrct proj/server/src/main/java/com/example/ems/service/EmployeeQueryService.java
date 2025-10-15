package com.example.ems.service;

import com.example.ems.dto.EmployeeWithDept;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;
import static org.springframework.data.mongodb.core.aggregation.ConvertOperators.ToString;

@Service
public class EmployeeQueryService {

    private final MongoTemplate mongo;

    // Change these if your @Document(collection="...") uses other names
    @Value("${app.mongo.employeeCollection:employees}")
    private String EMP_COLLECTION;

    @Value("${app.mongo.departmentCollection:departments}")
    private String DEPT_COLLECTION;

    public EmployeeQueryService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    /**
     * Returns employees joined with department; optional case-insensitive search (first/last/email).
     */
    public List<EmployeeWithDept> listEmployeesExpanded(@Nullable String q) {
        List<AggregationOperation> ops = new ArrayList<>();

        if (q != null && !q.isBlank()) {
            Criteria regex = new Criteria().orOperator(
                    Criteria.where("first").regex(q, "i"),
                    Criteria.where("last").regex(q, "i"),
                    Criteria.where("email").regex(q, "i")
            );
            ops.add(match(regex));
        }

        // Join departments by deptId -> _id
        ops.add(lookup(DEPT_COLLECTION, "deptId", "_id", "dept"));
        ops.add(unwind("dept", true));

        // Project fields; convert ObjectIds to String for clean JSON
        ProjectionOperation proj = project()
                .and(ToString.toString("$_id")).as("id")
                .and("first").as("first")
                .and("last").as("last")
                .and("email").as("email")
                .and(ToString.toString("$dept._id")).as("deptId")
                .and("dept.name").as("deptName");

        ops.add(proj);

        Aggregation agg = newAggregation(ops);
        return mongo.aggregate(agg, EMP_COLLECTION, EmployeeWithDept.class).getMappedResults();
    }
}
