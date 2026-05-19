import SwiftUI

extension Color {
    static let dashBackground        = Color(hex: "#1B232E")
    static let dashOnSurface         = Color.white
    static let dashOnSurfaceMuted    = Color(hex: "#9AA3AE")

    static let dashSegment1Blue      = Color(hex: "#2F6FA6")
    static let dashSegment2Orange    = Color(hex: "#E6783A")
    static let dashSegment3Purple    = Color(hex: "#6E40C9")
    static let dashSegment4Yellow    = Color(hex: "#E8B935")
    static let dashSegment5Red       = Color(hex: "#D33D4F")
    static let dashSegment6Teal      = Color(hex: "#3FA9A6")

    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let r = Double((int >> 16) & 0xFF) / 255.0
        let g = Double((int >> 8)  & 0xFF) / 255.0
        let b = Double(int         & 0xFF) / 255.0
        self.init(red: r, green: g, blue: b)
    }
}
