from typing import List, Optional
from pydantic import BaseModel, Field


class FirmwareUpdateInfo(BaseModel):
    modelCode: str
    csc: str
    installedBuild: str = ""
    latestBuild: str
    testBuild: Optional[str] = None
    androidVersion: str
    oneUiVersion: str
    securityPatch: str
    releaseDate: str
    updateAvailable: bool = True
    changelogHighlights: List[str] = Field(default_factory=list)
    officialDocUrl: str
    source: str


class CommunityPost(BaseModel):
    source: str
    author: str
    title: str
    summary: str
    sentiment: str  # "Positivo" | "Mixto" | "Alerta"
    upvotes: int = 0
    url: str
    timestampLabel: str


class CommunityImpactReport(BaseModel):
    modelCode: str
    firmwareBuild: str
    overallScore: int
    batteryScore: int
    performanceScore: int
    thermalsScore: int
    cameraScore: int
    stabilityScore: int
    keyPros: List[str]
    keyIssues: List[str]
    verdict: str
    posts: List[CommunityPost]
