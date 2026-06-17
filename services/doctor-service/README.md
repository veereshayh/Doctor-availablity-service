# Doctor Service

Target port: `8082`

Database: `dhub_doctor`

Owns:

- Doctor profile
- Hospital master data
- Doctor certificate metadata
- Doctor photo metadata
- Doctor verification status

Move from monolith:

- `DoctorController`
- `HospitalController`
- `AdminDoctorVerificationController` doctor-approval write logic, later called by Admin Service
- `DoctorService`, `DoctorPhotoService`, `DoctorCertificateStorageService`, `DoctorVerificationService`
- `Hospitalservice`
- `Doctor`, `Hospital`, `DoctorVerificationStatus`
- doctor/hospital repositories and DTOs

Does not own:

- Doctor weekly timing rows
- Day-specific availability messages
- Patient subscriptions
- Patient notification inbox

