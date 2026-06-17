package com.doctoravailability.auth.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.doctoravailability.auth.model.RegistrationSaga;
import com.doctoravailability.auth.model.RegistrationSagaStatus;

/**
 * Persists registration Saga state and locates compensation work that needs to
 * be retried.
 */
public interface RegistrationSagaRepository extends JpaRepository<RegistrationSaga, String> {

	/**
	 * Returns a bounded batch of the oldest Sagas in a requested state.
	 *
	 * <p>Spring Data derives the query from the method name: filter by status,
	 * order by {@code updatedAt} ascending, and return at most twenty rows. The
	 * bound prevents one scheduler execution from monopolizing the service.</p>
	 */
	List<RegistrationSaga> findTop20ByStatusOrderByUpdatedAtAsc(RegistrationSagaStatus status);
}
