import SwiftUI

struct DonutSegmentData {
    let percent: Double
    let color: Color
    let label: String
}

struct BalanceDonutView: View {
    let segments: [DonutSegmentData]
    let balanceText: String

    var body: some View {
        ZStack {
            DonutShape(segments: segments)
            Text(balanceText)
                .font(.system(size: 26, weight: .semibold))
                .foregroundColor(.dashOnSurface)
        }
    }
}

struct DonutShape: View {
    let segments: [DonutSegmentData]

    var body: some View {
        GeometryReader { geo in
            let size = min(geo.size.width, geo.size.height)
            let lineWidth = size * 0.20
            let total = segments.reduce(0.0) { $0 + $1.percent }
            let gapFraction = 2.0 / 360.0
            var startAngle = Angle.degrees(-90)

            ZStack {
                ForEach(Array(segments.enumerated()), id: \.offset) { _, seg in
                    let sweep = Angle.degrees((seg.percent / total) * (360 - Double(segments.count) * 2))
                    let midAngle = startAngle + sweep / 2
                    let _ = { startAngle = startAngle + sweep + .degrees(2) }()

                    Circle()
                        .trim(from: 0, to: CGFloat(sweep.degrees / 360))
                        .stroke(seg.color, style: StrokeStyle(lineWidth: lineWidth, lineCap: .butt))
                        .rotationEffect(midAngle - sweep / 2 + .degrees(90))
                        .frame(width: size - lineWidth, height: size - lineWidth)
                }
            }
            .frame(width: geo.size.width, height: geo.size.height)
        }
    }
}
