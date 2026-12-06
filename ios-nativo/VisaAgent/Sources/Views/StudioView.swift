import SwiftUI

struct StudioView: View {
    @EnvironmentObject private var store: Store
    @State private var tab = "preview"
    @State private var log = ""
    @State private var plan = ""
    @State private var repo = ""
    @State private var project = ""
    @State private var idea = ""
    @State private var busy = false

    private let tabs = [("preview", "Preview"), ("github", "GitHub"), ("vercel", "Vercel"), ("plan", "Build plan")]

    var body: some View {
        VStack(spacing: 0) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    ForEach(tabs, id: \.0) { item in
                        Button { tab = item.0 } label: {
                            Text(item.1)
                                .font(.system(size: 12.5, weight: .semibold))
                                .padding(.horizontal, 14).padding(.vertical, 8)
                                .background(tab == item.0 ? Theme.ink : Theme.surface, in: Capsule())
                                .foregroundColor(tab == item.0 ? .white : Theme.dim)
                                .overlay(Capsule().stroke(tab == item.0 ? Color.clear : Theme.line, lineWidth: 1))
                        }
                        .buttonStyle(PressScale())
                    }
                }
                .padding(.horizontal, 16).padding(.vertical, 8)
            }

            ScrollView {
                VStack(spacing: 12) {
                    if tab == "preview" { previewCard }
                    if tab == "github" { githubCard }
                    if tab == "vercel" { vercelCard }
                    if tab == "plan" { planCard }
                    if !log.isEmpty { Text(log).font(.system(size: 12)).foregroundColor(Theme.dim).padding(12).frame(maxWidth: .infinity, alignment: .leading).glass() }
                }
                .padding(16)
            }
        }
        .onAppear { repo = store.vault.ghRepo; project = store.vault.vercelProject }
    }

    private var previewCard: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Preview").font(.system(size: 15, weight: .semibold)).foregroundColor(Theme.ink)
            Text("Open the live project inside the app browser.").font(.system(size: 12.5)).foregroundColor(Theme.dim)
            Link("Open live preview", destination: URL(string: "https://snbwallet365-ops.github.io/teamily/")!)
                .font(.system(size: 13, weight: .semibold))
                .padding(.horizontal, 16).padding(.vertical, 10)
                .background(Theme.ink, in: Capsule()).foregroundColor(.white)
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading).glass()
    }

    private var githubCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("GitHub sync").font(.system(size: 15, weight: .semibold)).foregroundColor(Theme.ink)
            Text("Token stays in the device keychain.").font(.system(size: 12.5)).foregroundColor(Theme.dim)
            TextField("owner/repo", text: $repo)
                .textInputAutocapitalization(.never).padding(12)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: 16)).overlay(RoundedRectangle(cornerRadius: 16).stroke(Theme.line))
            Button { Task { await checkRepo() } } label: { Text("Check repo") }
                .buttonStyle(GradientButtonStyle())
                .disabled(busy)
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading).glass()
    }

    private var vercelCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Vercel").font(.system(size: 15, weight: .semibold)).foregroundColor(Theme.ink)
            Text("List projects and redeploy the latest build.").font(.system(size: 12.5)).foregroundColor(Theme.dim)
            TextField("project id or name", text: $project)
                .textInputAutocapitalization(.never).padding(12)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: 16)).overlay(RoundedRectangle(cornerRadius: 16).stroke(Theme.line))
            Button { Task { await listVercel() } } label: { Text("List projects") }
                .buttonStyle(GradientButtonStyle())
                .disabled(busy)
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading).glass()
    }

    private var planCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("AI build plan").font(.system(size: 15, weight: .semibold)).foregroundColor(Theme.ink)
            Text("Describe the project. Coarena returns a prioritized plan.").font(.system(size: 12.5)).foregroundColor(Theme.dim)
            TextEditor(text: $idea)
                .frame(height: 90).padding(8)
                .background(Theme.surface, in: RoundedRectangle(cornerRadius: 16)).overlay(RoundedRectangle(cornerRadius: 16).stroke(Theme.line))
            Button { Task { await makePlan() } } label: { Text("Generate plan") }
                .buttonStyle(GradientButtonStyle())
                .disabled(busy)
            if !plan.isEmpty {
                Text(plan).font(.system(size: 13)).foregroundColor(Theme.ink)
            }
        }
        .padding(16).frame(maxWidth: .infinity, alignment: .leading).glass()
    }

    private func call(_ url: String, method: String, token: String?, body: String?) async -> String {
        guard let u = URL(string: url) else { return "Bad URL" }
        var request = URLRequest(url: u)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        if let token, !token.isEmpty { request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        if let body {
            request.httpBody = body.data(using: .utf8)
            request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        }
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            let code = (response as? HTTPURLResponse)?.statusCode ?? 0
            let text = String(data: data, encoding: .utf8) ?? ""
            return "HTTP \(code) · " + String(text.prefix(240))
        } catch {
            return "Network error: \(error.localizedDescription)"
        }
    }

    private func checkRepo() async {
        busy = true; defer { busy = false }
        let token = store.vault.ghToken
        if token.isEmpty { log = "Add a GitHub token in Settings first."; return }
        log = await call("https://api.github.com/repos/\(repo)", method: "GET", token: token, body: nil)
    }

    private func listVercel() async {
        busy = true; defer { busy = false }
        let token = store.vault.vercelToken
        if token.isEmpty { log = "Add a Vercel token in Settings first."; return }
        log = await call("https://api.vercel.com/v9/projects", method: "GET", token: token, body: nil)
    }

    private func makePlan() async {
        busy = true; defer { busy = false }
        let key = store.vault.apiKey
        if key.isEmpty {
            plan = "1. Define scope\n2. Build the agent shell\n3. Add checklists\n4. Ship to TestFlight"
            return
        }
        let payload = "{\"model\":\"\(store.vault.model)\",\"messages\":[{\"role\":\"user\",\"content\":\"Give a prioritized 4 phase build plan with setup steps for: \(idea)\"}]}"
        plan = await call("https://coarena.ai/api/v1/chat/completions", method: "POST", token: key, body: payload)
    }
}
