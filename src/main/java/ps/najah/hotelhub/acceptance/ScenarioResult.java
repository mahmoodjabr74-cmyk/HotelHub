package ps.najah.hotelhub.acceptance;

/** Expected vs actual outcome of one Appendix A scenario. */
public record ScenarioResult(String id, String scenario, String expected, String actual, boolean passed) {
}
