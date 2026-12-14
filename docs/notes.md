# Deployment Notes

This deployment adds a minimal HTTP adapter to make the supplied console-based Java application verifiable over a VPS public IP and TCP port 8080. The original `EquipmentCheckoutSystem` console program remains in the source tree. Both entry points use the custom `EquipmentLinkedList` implementation.

## Constraints and known limitations
- The application stores data in memory only. Restarting the container clears the inventory and checkouts. Persistent storage/database support was not part of the supplied Phase Two project.
- The API is intended for coursework demonstration, not public production use with sensitive data. It has no authentication or TLS termination. For a public production service, place it behind HTTPS and add authentication and request controls.
- Docker build and public VPS operation must be verified on the student's target host.
