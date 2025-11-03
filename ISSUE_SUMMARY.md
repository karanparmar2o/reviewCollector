# Issue Summary: Spring Boot not saving FastAPI/Gemini analysis results

## Symptoms
- The FastAPI endpoint at `/analyze/company` returns a valid JSON analysis (verified with curl).
- The Spring Boot app (`reviewCollector`) triggers the call but analysis results are not saved into the `company_analysis` table.
- No suggestions (from the Gemini response) are persisted in the DB.

## Root causes discovered
1. Invalid JPQL query in `ReviewRepository`:
   - Original code used a JPQL query with `LIMIT 100`:
     `SELECT r FROM Review r WHERE r.company = ?1 AND r.status = ?2 ORDER BY r.timestamp DESC LIMIT 100`
   - JPQL does not support the `LIMIT` clause; this would cause a runtime/parse error when Spring Data tries to create the method, preventing the service flow from running and thus blocking saving results.

2. Fragile parsing of `overall_sentiment` key:
   - FastAPI/Gemini responses may use `overall_sentiment_score`, `overall_sentiment`, or other variants. The service expected only `overall_sentiment`, which could lead to a default value and confusion.

3. Minor client robustness issues:
   - The HTTP client (RestTemplate) did not set an `Accept` header or explicitly check for non-2xx responses before attempting JSON parsing. This made errors less visible in logs.

4. Inconsistent review status strings:
   - The code previously set processed reviews to `PROCESSED` but fetched with `processed_for_sentiment` — inconsistent casing/values can cause logical issues when other parts of the system expect a particular status string.

## Changes made (summary)
1. `ReviewRepository`:
   - Removed the JPQL `LIMIT` query and added a Spring Data derived query:
     `List<Review> findTop100ByCompanyAndStatusOrderByTimestampDesc(Company company, String status);`
   - This avoids JPQL `LIMIT` usage and returns up to 100 latest reviews.

2. `CompanyAnalysisService`:
   - Calls the new `findTop100ByCompanyAndStatusOrderByTimestampDesc` method.
   - Added fallback checks for multiple keys when extracting the overall sentiment (`overall_sentiment`, `overall_sentiment_score`, `overallSentiment`).
   - Normalized processed review status to `processed` after saving (previously `PROCESSED`).

3. `CompanyAnalysisClient`:
   - Added `Accept: application/json` header.
   - Checks the HTTP status and logs/returns an error map for non-2xx responses instead of blindly parsing the body.
   - Suppressed an unchecked-conversion warning when mapping the JSON into `Map<String,Object>`.

4. Documentation:
   - Added this `ISSUE_SUMMARY.md` describing the problem and the fixes.

## How to test locally
1. Start the FastAPI service (reviewllm) on port 8000 and ensure it responds to `/analyze/company`.
2. Start MySQL and the Spring Boot app (reviewCollector) configured to connect to the DB shown in `application.properties`.
3. Ensure there is a `Company` row with an ID you will use in the request and reviews with status `processed_for_sentiment`.
4. Trigger the Spring endpoint to analyze a company (example using curl against Spring):

```bash
curl -X POST http://localhost:8080/company/1/analyze
```

5. Verify the `company_analysis` table has a new row and that `analysis_json` contains the suggestions array.

6. Alternatively test FastAPI directly:

```bash
curl --location 'http://localhost:8000/analyze/company' \
--header 'Content-Type: application/json' \
--data '{
  "company_name": "TechCorp",
  "reviews": [
    { "id": 1, "text": "Customer support was friendly but the delivery was slow", "sentiment_score": 0.72 }
  ]
}'
```

## Next steps / recommendations
- Align status value names across the system (e.g. use constants or an enum) so all modules share the same status string values.
- Add unit/integration tests for the service behavior (mock FastAPI) to verify the persistence flow.
- Add better error metrics/logging (correlate request IDs) so remote call failures are visible in monitoring.
- Consider using WebClient (reactive) or a configured RestTemplate bean for better configuration and testability.


If you'd like, I can:
- Run/fix a failing build and write a small integration test that mocks the FastAPI client and asserts DB save.
- Add constants for review status values and update all usages.
