import SwiftUI

struct KpiBarData {
    let heightFraction: Double
    let color: Color
}

struct KpiTileView: View {
    let caption: String
    let bars: [KpiBarData]

    var body: some View {
        VStack(alignment: .center, spacing: 6) {
            GeometryReader { geo in
                HStack(alignment: .bottom, spacing: geo.size.width / Double(bars.count * 4)) {
                    ForEach(Array(bars.enumerated()), id: \.offset) { _, bar in
                        Rectangle()
                            .fill(bar.color)
                            .frame(
                                width: geo.size.width / Double(bars.count * 2),
                                height: geo.size.height * bar.heightFraction
                            )
                    }
                }
                .frame(maxHeight: .infinity, alignment: .bottom)
            }
            .frame(height: 32)
            Text(caption)
                .font(.system(size: 11))
                .foregroundColor(.dashOnSurfaceMuted)
                .multilineTextAlignment(.center)
        }
    }
}
