import SwiftUI

enum Theme {
    // FreeMilk palette
    static let ink = Color(red: 0.067, green: 0.067, blue: 0.067)      // #111111
    static let dim = Color(red: 0.420, green: 0.396, blue: 0.376)      // #6B6560
    static let faint = Color(red: 0.612, green: 0.588, blue: 0.561)    // #9C968F
    static let canvas = Color(red: 1.000, green: 0.984, blue: 0.949)   // #FFFBF2
    static let surface = Color.white                                    // #FFFFFF
    static let surface2 = Color(red: 0.953, green: 0.937, blue: 0.910)  // #F3EFE8
    static let line = Color(red: 0.918, green: 0.890, blue: 0.847)      // #EAE3D8

    static let green = Color(red: 0.184, green: 0.706, blue: 0.341)     // #2FB457
    static let sky = Color(red: 0.557, green: 0.796, blue: 0.961)       // #8ECBF5
    static let mintSoft = Color(red: 0.659, green: 0.902, blue: 0.690)  // #A8E6B0
    static let peach = Color(red: 1.000, green: 0.851, blue: 0.702)     // #FFD9B3
    static let brown = Color(red: 0.541, green: 0.353, blue: 0.169)     // #8A5A2B

    static let palette: [Color] = [sky, mintSoft, peach, green, sky, peach]

    // legacy accent names mapped onto the FreeMilk palette
    static let violet = ink
    static let blue = sky
    static let cyan = sky
    static let pink = peach
    static let mint = green
    static let amber = brown


    static func tint(_ index: Int) -> Color {
        palette[abs(index) % palette.count]
    }

    static var brand: LinearGradient {
        LinearGradient(colors: [Color(red: 0.11, green: 0.11, blue: 0.11), ink], startPoint: .top, endPoint: .bottom)
    }

    static func wash(_ color: Color) -> LinearGradient {
        LinearGradient(colors: [color.opacity(0.30), color.opacity(0.12)], startPoint: .topLeading, endPoint: .bottomTrailing)
    }

    static var canvasGradient: LinearGradient {
        LinearGradient(colors: [Color.white, canvas, Color(red: 0.93, green: 0.95, blue: 1.0)],
                       startPoint: .top, endPoint: .bottom)
    }
}

struct GlassCard: ViewModifier {
    var radius: CGFloat = 22
    func body(content: Content) -> some View {
        content
            .background(.ultraThinMaterial, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .stroke(Color.white.opacity(0.65), lineWidth: 1)
            )
            .shadow(color: Color(red: 0.10, green: 0.15, blue: 0.34).opacity(0.10), radius: 18, x: 0, y: 10)
    }
}

extension View {
    func glass(radius: CGFloat = 22) -> some View { modifier(GlassCard(radius: radius)) }
    func screenPadding() -> some View { padding(.horizontal, 16) }
}

struct PressableStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? 0.96 : 1)
            .animation(.spring(response: 0.26, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

struct GradientButtonStyle: ButtonStyle {
    var radius: CGFloat = 16
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 15, weight: .semibold))
            .foregroundColor(.white)
            .padding(.vertical, 13)
            .frame(maxWidth: .infinity)
            .background(Theme.brand, in: RoundedRectangle(cornerRadius: radius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: radius, style: .continuous)
                    .stroke(Color.white.opacity(0.35), lineWidth: 1)
            )
            .shadow(color: Theme.violet.opacity(configuration.isPressed ? 0.55 : 0.30),
                    radius: configuration.isPressed ? 22 : 12, x: 0, y: 8)
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.easeOut(duration: 0.16), value: configuration.isPressed)
    }
}

struct BackgroundView: View {
    var body: some View {
        ZStack {
            Theme.canvasGradient
            Circle()
                .fill(Theme.violet.opacity(0.20))
                .frame(width: 320, height: 320)
                .blur(radius: 90)
                .offset(x: -120, y: -260)
            Circle()
                .fill(Theme.cyan.opacity(0.18))
                .frame(width: 300, height: 300)
                .blur(radius: 90)
                .offset(x: 140, y: -180)
            Circle()
                .fill(Theme.pink.opacity(0.12))
                .frame(width: 320, height: 320)
                .blur(radius: 100)
                .offset(x: 120, y: 340)
        }
        .ignoresSafeArea()
    }
}
