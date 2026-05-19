import SwiftUI

struct CategoryData {
    let id: String
    let label: String
    let icon: String
    let color: Color
}

struct CategoryCellView: View {
    let category: CategoryData
    let onTap: (String) -> Void

    var body: some View {
        Button(action: { onTap(category.id) }) {
            VStack(spacing: 4) {
                Text(category.icon)
                    .font(.system(size: 36))
                    .foregroundColor(category.color)
                Text(category.label)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundColor(.dashOnSurface)
                    .multilineTextAlignment(.center)
            }
            .padding(8)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(category.label)
    }
}

struct CategoryGridView: View {
    let categories: [CategoryData]
    let onTap: (String) -> Void

    var columns: [GridItem] { Array(repeating: GridItem(.flexible()), count: 3) }

    var body: some View {
        LazyVGrid(columns: columns, spacing: 16) {
            ForEach(categories, id: \.id) { cat in
                CategoryCellView(category: cat, onTap: onTap)
            }
        }
    }
}
