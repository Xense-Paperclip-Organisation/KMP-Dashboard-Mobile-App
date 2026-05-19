import SwiftUI

struct DashboardView: View {
    @StateObject private var vm = DashboardViewModel()

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 28) {
                    BalanceDonutView(
                        segments: vm.donutSegments,
                        balanceText: vm.balanceText
                    )
                    .frame(width: 260, height: 260)

                    HStack(spacing: 16) {
                        ForEach(Array(vm.kpis.enumerated()), id: \.offset) { _, kpi in
                            KpiTileView(caption: kpi.caption, bars: kpi.bars)
                                .frame(maxWidth: .infinity)
                        }
                    }

                    CategoryGridView(categories: vm.categories) { id in
                        vm.openCategory(id: id)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 24)
            }
            .background(Color.dashBackground)
            .navigationTitle("Dashboard")
            .navigationBarTitleDisplayMode(.inline)
            .toolbarBackground(Color.dashBackground, for: .navigationBar)
            .toolbarColorScheme(.dark, for: .navigationBar)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Menu {
                        Button("Settings") {}
                    } label: {
                        Image(systemName: "ellipsis")
                            .foregroundColor(.dashOnSurface)
                    }
                }
            }
        }
    }
}

#Preview {
    DashboardView()
}
