package com.parasol;

import java.util.List;

import com.parasol.model.Claim;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/claims")
@Produces(MediaType.APPLICATION_JSON)
public class ClaimsResource {

    @Context
    UriInfo uriInfo;

    @GET
    public List<Claim> getAllClaims() {
        return Claim.listAll(); // NOSONAR
    }

    @GET
    @Path("/{claimNumber}")
    public Response getClaim(@PathParam("claimNumber") String claimNumber) {
        Claim claim = Claim.find("claimNumber", claimNumber).firstResult(); // NOSONAR
        if (claim != null) {
            return Response.ok(claim).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createClaim(ClaimRequest request) {
        if (request == null || isBlank(request.claimNumber())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("claimNumber is required")
                    .build();
        }
        if (Claim.find("claimNumber", request.claimNumber()).firstResult() != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("A claim with claimNumber " + request.claimNumber() + " already exists")
                    .build();
        }

        Claim claim = new Claim();
        claim.claimNumber = request.claimNumber();
        copyRequestToClaim(request, claim);
        claim.persist();

        return Response.created(
                uriInfo.getAbsolutePathBuilder().path(claim.claimNumber).build())
                .entity(claim)
                .build();
    }

    @PUT
    @Path("/{claimNumber}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateClaim(@PathParam("claimNumber") String claimNumber, ClaimRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (request.claimNumber() != null && !claimNumber.equals(request.claimNumber())) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("claimNumber cannot be changed")
                    .build();
        }

        Claim claim = Claim.find("claimNumber", claimNumber).firstResult();
        if (claim == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        copyRequestToClaim(request, claim);

        return Response.ok(claim).build();
    }

    private void copyRequestToClaim(ClaimRequest request, Claim claim) {
        if (request.category() != null) {
            claim.setCategory(request.category());
        }
        if (request.clientName() != null) {
            claim.clientName = request.clientName();
        }
        if (request.clientEmail() != null) {
            claim.clientEmail = request.clientEmail();
        }
        if (request.clientPhone() != null) {
            claim.clientPhone = request.clientPhone();
        }
        if (request.policyNumber() != null) {
            claim.policyNumber = request.policyNumber();
        }
        if (request.status() != null) {
            claim.setStatus(request.status());
        }
        if (request.dateOfEvent() != null) {
            claim.dateOfEvent = request.dateOfEvent();
        }
        if (request.locationOfEvent() != null) {
            claim.locationOfEvent = request.locationOfEvent();
        }
        if (request.summary() != null) {
            claim.summary = request.summary();
        }
        if (request.estimatedAmount() != null) {
            claim.estimatedAmount = request.estimatedAmount();
        }
        if (request.adjuster() != null) {
            claim.setAdjuster(request.adjuster());
        }
        if (request.images() != null) {
            claim.images = request.images();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
