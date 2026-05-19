import Foundation
import SwiftUI

// In production this would wrap DashboardStore via SKIE-exported AsyncSequence.
// For this build (Linux host / no Xcode), we provide a Swift-native ViewModel that
// returns the same fixture data as FakeDashboardRepository.
// The shared module's DashboardStore is available at link time when built with Xcode.
@MainActor
final class DashboardViewModel: ObservableObject {
    @Published var balanceText: String = "$5,639"
    @Published var donutSegments: [DonutSegmentData] = []
    @Published var kpis: [KpiTileViewData] = []
    @Published var categories: [CategoryData] = []

    init() { load() }

    private func load() {
        donutSegments = [
            DonutSegmentData(percent: 17, color: .dashSegment1Blue,   label: "17%"),
            DonutSegmentData(percent: 13, color: .dashSegment2Orange, label: "13%"),
            DonutSegmentData(percent: 20, color: .dashSegment3Purple, label: "20%"),
            DonutSegmentData(percent:  9, color: .dashSegment4Yellow, label:  "9%"),
            DonutSegmentData(percent: 23, color: .dashSegment5Red,    label: "23%"),
            DonutSegmentData(percent: 18, color: .dashSegment6Teal,   label: "18%"),
        ]
        kpis = [
            KpiTileViewData(caption: "Solum facilis ne vim,\ntractatos petentium",
                            bars: [.init(heightFraction: 0.6, color: .dashSegment5Red),
                                   .init(heightFraction: 1.0, color: .dashSegment6Teal),
                                   .init(heightFraction: 0.4, color: .dashSegment5Red),
                                   .init(heightFraction: 0.7, color: .dashSegment6Teal)]),
            KpiTileViewData(caption: "Solum facilis ne vim,\ntractatos petentium",
                            bars: [.init(heightFraction: 0.5, color: .dashSegment4Yellow),
                                   .init(heightFraction: 0.9, color: .dashSegment1Blue),
                                   .init(heightFraction: 0.3, color: .dashSegment4Yellow),
                                   .init(heightFraction: 0.8, color: .dashSegment1Blue)]),
        ]
        categories = [
            CategoryData(id: "family",        label: "Family",        icon: "👨‍👩‍👧", color: .dashSegment5Red),
            CategoryData(id: "purchases",     label: "Purchases",     icon: "🛍",    color: .dashSegment6Teal),
            CategoryData(id: "food",          label: "Food",          icon: "🍴",   color: .dashSegment2Orange),
            CategoryData(id: "personal",      label: "Personal",      icon: "🎁",   color: .dashSegment1Blue),
            CategoryData(id: "entertainment", label: "Entertainment", icon: "🎈",   color: .dashSegment3Purple),
            CategoryData(id: "transport",     label: "Transport",     icon: "🚗",   color: .dashSegment4Yellow),
        ]
    }

    func openCategory(id: String) { print("openCategory: \(id)") }
}

struct KpiTileViewData { let caption: String; let bars: [KpiBarData] }
