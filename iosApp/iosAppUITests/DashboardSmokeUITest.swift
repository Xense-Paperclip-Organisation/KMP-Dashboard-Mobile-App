import XCTest

final class DashboardSmokeUITest: XCTestCase {
    var app: XCUIApplication!

    override func setUpWithError() throws {
        continueAfterFailure = false
        app = XCUIApplication()
        app.launch()
    }

    func testDashboardTitleVisible() {
        XCTAssertTrue(app.navigationBars["Dashboard"].exists)
    }

    func testCategoriesVisible() {
        XCTAssertTrue(app.buttons["Family"].exists)
        XCTAssertTrue(app.buttons["Purchases"].exists)
        XCTAssertTrue(app.buttons["Food"].exists)
        XCTAssertTrue(app.buttons["Transport"].exists)
    }
}
